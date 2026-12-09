import { useMemo, useState } from 'react'
import { get, post } from '../../services/api'
import { Modal, Icon } from '../../components/ui'
import { PageHead, Button, Panel, DataTable, Field, Input, Select, useLoad, Loading, ErrorBox, errText, dateLabel } from '../../app/shared'

const emptyLine = () => ({ nombre: '', cantidad: '1' })
const pendingFor = detail => Math.max(0, Number(detail.cantidad || 0) - Number(detail.devuelta || 0))

export function Containers({ notify, user }) {
  const admin = user?.rol === 'ADMINISTRADOR'
  const types = useLoad(() => get('/envases/tipos'), [])
  const loans = useLoad(() => get(admin ? '/envases/prestamos' : '/envases/prestamos/mias'), [admin])
  const [lines, setLines] = useState([emptyLine()])
  const [modal, setModal] = useState('')
  const [busy, setBusy] = useState(false)
  const [typeForm, setTypeForm] = useState({ nombre: '', descripcion: '' })
  const [returnForm, setReturnForm] = useState({ detalleId: '', cantidad: '1' })

  const records = useMemo(() => (loans.data || []).flatMap(record => {
    const loan = record.prestamo || record
    return (record.detalles || record.productos || []).map(detail => ({
      ...detail,
      prestamoId: loan.id,
      fechaPrestamo: loan.fecha,
      empleado: loan.usuario?.nombre || loan.usuario?.username || '—',
      pendientes: pendingFor(detail),
    }))
  }).sort((a, b) => new Date(b.fechaPrestamo || 0) - new Date(a.fechaPrestamo || 0)), [loans.data])
  const pending = records.filter(detail => detail.pendientes > 0)
  const totalOwed = pending.reduce((sum, detail) => sum + detail.pendientes, 0)
  const typeOptions = (types.data || []).filter(type => type.activo !== false).map(type => ({ value: type.id, label: type.nombre }))
  const returnOptions = pending.map(detail => ({ value: detail.id, label: `${detail.tipo?.nombre || 'Envase'} · préstamo #${detail.prestamoId} · ${detail.pendientes} pendientes` }))

  function updateLine(index, key, value) {
    setLines(current => current.map((line, i) => i === index ? { ...line, [key]: value } : line))
  }

  async function createLoan(event) {
    event.preventDefault()
    if (lines.some(line => !line.nombre.trim() || !Number.isInteger(Number(line.cantidad)) || Number(line.cantidad) < 1)) {
      notify('Escribe el tipo de envase y una cantidad entera mayor a cero en cada renglón.', 'error')
      return
    }
    const envases = lines.map(line => ({ nombre: line.nombre.trim(), cantidad: Number(line.cantidad) }))
    setBusy(true)
    try {
      await post('/envases/prestamos', { envases })
      notify('Préstamo registrado y añadido al historial.')
      setLines([emptyLine()])
      loans.reload()
    } catch (error) {
      notify(errText(error), 'error')
    } finally { setBusy(false) }
  }

  async function createType(event) {
    event.preventDefault()
    setBusy(true)
    try {
      await post('/envases/tipos', { nombre: typeForm.nombre.trim(), descripcion: typeForm.descripcion.trim() })
      notify('Tipo de envase creado.')
      setTypeForm({ nombre: '', descripcion: '' })
      setModal('')
      types.reload()
    } catch (error) { notify(errText(error), 'error') }
    finally { setBusy(false) }
  }

  async function returnBottle(event) {
    event.preventDefault()
    const selected = pending.find(detail => String(detail.id) === String(returnForm.detalleId))
    const quantity = Number(returnForm.cantidad)
    if (!selected || !Number.isInteger(quantity) || quantity < 1 || quantity > selected.pendientes) {
      notify('La cantidad debe ser un entero entre 1 y los envases pendientes.', 'error')
      return
    }
    setBusy(true)
    try {
      await post('/envases/devoluciones', { detalleId: Number(returnForm.detalleId), cantidad: quantity })
      notify('Devolución registrada.')
      setModal('')
      setReturnForm({ detalleId: '', cantidad: '1' })
      loans.reload()
    } catch (error) { notify(errText(error), 'error') }
    finally { setBusy(false) }
  }

  return <>
    <PageHead title="Envases" subtitle={admin ? 'Administra tipos, registra préstamos y controla devoluciones.' : 'Registra préstamos y consulta el seguimiento de tus envases.'} eyebrow="OPERACIÓN · ENVASES">
      {admin && <Button onClick={() => setModal('type')}>Nuevo tipo</Button>}
    </PageHead>

    <div className="container-workspace">
      <Panel title="Registrar préstamo" caption="Escribe el tipo de envase y captura las piezas entregadas." className="container-loan-panel">
        <form className="stack-form" onSubmit={createLoan}>
            <div className="container-lines">
              {lines.map((line, index) => <div className="container-line" key={index}>
                <Field label={`Tipo de envase ${index + 1}`}><Input value={line.nombre} onChange={value => updateLine(index, 'nombre', value)} maxLength={80} placeholder="Ej. Garrafón de 20 litros" required/></Field>
                <Field label="Cantidad"><Input type="number" min="1" step="1" value={line.cantidad} onChange={value => updateLine(index, 'cantidad', value)} required/></Field>
                {lines.length > 1 && <button className="remove-line" type="button" aria-label={`Quitar renglón ${index + 1}`} onClick={() => setLines(current => current.filter((_, i) => i !== index))}><Icon name="close" size={16}/></button>}
              </div>)}
            </div>
            <div className="container-form-actions">
              <button className="add-line" type="button" onClick={() => setLines(current => [...current, emptyLine()])}><Icon name="plus" size={16}/> Agregar otro tipo</button>
              <Button variant="primary" icon="plus" type="submit" disabled={busy}>{busy ? 'Guardando…' : 'Registrar préstamo'}</Button>
            </div>
        </form>
      </Panel>

      {admin && <Panel title="Tipos de envase" caption={`${typeOptions.length} tipos disponibles`} className="container-types-panel" action={<button className="text-link" onClick={() => setModal('type')}>Agregar tipo <Icon name="plus" size={14}/></button>}>
        {types.loading ? <Loading/> : types.error ? <ErrorBox message={types.error} onRetry={types.reload}/> : <DataTable columns={[{ key: 'nombre', label: 'ENVASE', render: type => <b>{type.nombre}</b> }, { key: 'descripcion', label: 'DESCRIPCIÓN', render: type => type.descripcion || '—' }, { key: 'activo', label: 'ESTADO', render: type => <span className={`stock-badge ${type.activo === false ? 'stock-low' : 'stock-ok'}`}>{type.activo === false ? 'Inactivo' : 'Disponible'}</span> }]} rows={types.data || []} emptyTitle="Sin tipos de envase" emptyDetail="Crea un tipo para empezar a registrar préstamos."/>}
      </Panel>}
    </div>

    <Panel title={admin ? 'Historial de préstamos' : 'Mis préstamos'} caption={admin ? `${pending.length} renglones pendientes · ${totalOwed} envases por devolver` : `${pending.length} renglones pendientes · ${totalOwed} envases por devolver`} action={admin && pending.length > 0 ? <button className="text-link" onClick={() => { setReturnForm({ detalleId: String(pending[0]?.id || ''), cantidad: '1' }); setModal('return') }}>Registrar devolución</button> : null}>
      {loans.loading ? <Loading/> : loans.error ? <ErrorBox message={loans.error} onRetry={loans.reload}/> : <DataTable columns={[
        { key: 'id', label: 'PRÉSTAMO', render: detail => <b className="mono">#{detail.prestamoId}</b> },
        { key: 'fecha', label: 'FECHA', render: detail => dateLabel(detail.fechaPrestamo) },
        ...(admin ? [{ key: 'empleado', label: 'EMPLEADO', render: detail => detail.empleado }] : []),
        { key: 'envase', label: 'ENVASE', render: detail => detail.tipo?.nombre || 'Envase' },
        { key: 'cantidad', label: 'PRESTADOS', render: detail => <b>{detail.cantidad}</b> },
        { key: 'devuelta', label: 'DEVUELTOS', render: detail => detail.devuelta || 0 },
        { key: 'pendientes', label: 'PENDIENTES', render: detail => <b>{detail.pendientes}</b> },
        { key: 'estado', label: 'ESTADO', render: detail => <span className={`stock-badge ${detail.pendientes ? 'stock-low' : 'stock-ok'}`}>{detail.pendientes ? 'Pendiente' : 'Devuelto'}</span> },
        ...(admin ? [{ key: 'acciones', label: '', render: detail => detail.pendientes > 0 ? <div className="row-actions"><button className="row-action-return" onClick={() => { setReturnForm({ detalleId: String(detail.id), cantidad: '1' }); setModal('return') }}>Devolver</button></div> : null }] : []),
      ]} rows={records} emptyTitle="Sin préstamos registrados" emptyDetail="Al registrar un préstamo aparecerá aquí con su estado de devolución."/>}
    </Panel>

    {admin && modal === 'type' && <Modal title="Nuevo tipo de envase" onClose={() => setModal('')}><form className="stack-form" onSubmit={createType}><Field label="Nombre" hint="Usa un nombre reconocible para el equipo."><Input value={typeForm.nombre} onChange={value => setTypeForm({ ...typeForm, nombre: value })} maxLength={80} required placeholder="Ej. Garrafón de 20 litros"/></Field><Field label="Descripción"><Input value={typeForm.descripcion} onChange={value => setTypeForm({ ...typeForm, descripcion: value })} maxLength={255} placeholder="Capacidad o presentación (opcional)"/></Field><div className="modal-actions"><Button onClick={() => setModal('')}>Cancelar</Button><Button variant="primary" type="submit" disabled={busy}>{busy ? 'Guardando…' : 'Guardar tipo'}</Button></div></form></Modal>}

    {admin && modal === 'return' && <Modal title="Registrar devolución" onClose={() => setModal('')}><form className="stack-form" onSubmit={returnBottle}><Field label="Préstamo pendiente"><Select value={returnForm.detalleId} onChange={value => setReturnForm({ ...returnForm, detalleId: value, cantidad: '1' })} options={returnOptions} required/></Field><Field label="Cantidad devuelta"><Input type="number" min="1" max={pending.find(detail => String(detail.id) === String(returnForm.detalleId))?.pendientes || 1} step="1" value={returnForm.cantidad} onChange={value => setReturnForm({ ...returnForm, cantidad: value })} required/></Field><div className="modal-actions"><Button onClick={() => setModal('')}>Cancelar</Button><Button variant="primary" type="submit" disabled={busy}>{busy ? 'Guardando…' : 'Confirmar devolución'}</Button></div></form></Modal>}
  </>
}
