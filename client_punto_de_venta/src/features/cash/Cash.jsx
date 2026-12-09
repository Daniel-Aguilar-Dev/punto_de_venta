import { useState } from 'react'
import { get, post } from '../../services/api'
import { Icon, Modal } from '../../components/ui'
import { PageHead, Button, Panel, DataTable, Metric, Field, Input, useLoad, Loading, ErrorBox, money, dateLabel, errText } from '../../app/shared'

export function Cash({ notify, user }) {
  const admin = user?.rol === 'ADMINISTRADOR'
  const current = useLoad(() => get('/caja/actual'), [])
  const history = useLoad(() => get(admin ? '/caja/cortes' : '/caja/cortes/mios'), [admin])
  const [modal, setModal] = useState('')
  const [amount, setAmount] = useState('')
  const [reason, setReason] = useState('')
  const [busy, setBusy] = useState(false)

  async function run(event) {
    event.preventDefault()
    setBusy(true)
    try {
      if (modal === 'open') await post('/caja/abrir', { fondoInicial: Number(amount) })
      if (modal === 'in' || modal === 'out') await post('/caja/movimientos', { tipo: modal === 'in' ? 'ENTRADA' : 'SALIDA', monto: Number(amount), motivo: reason.trim() })
      if (modal === 'close') await post('/caja/cortes', { efectivoContado: Number(amount) })
      notify('Operación de caja completada.')
      setModal(''); setAmount(''); setReason('')
      current.reload(); history.reload()
    } catch (error) { notify(errText(error), 'error') }
    finally { setBusy(false) }
  }

  const open = Boolean(current.data)
  return <>
    <PageHead title="Caja" subtitle="Controla apertura, movimientos y cortes de efectivo." eyebrow="OPERACIÓN · CAJA">
      {open ? <><Button onClick={() => setModal('in')}>Registrar entrada</Button><Button onClick={() => setModal('out')}>Registrar salida</Button><Button variant="primary" onClick={() => setModal('close')}>Realizar corte</Button></> : <Button variant="primary" icon="plus" onClick={() => setModal('open')}>Abrir caja</Button>}
    </PageHead>
    {current.loading ? <div className="cash-status-card"><Loading/></div> : current.error ? <ErrorBox message={current.error} onRetry={current.reload}/> : <>
      <div className="cash-status-card"><div className={`cash-state-icon ${open ? 'cash-open' : 'cash-closed'}`}><Icon name="cash" size={23}/></div><div className="cash-state-copy"><span className="eyebrow">ESTADO DE SESIÓN</span><h2>{open ? 'Caja abierta' : 'Caja cerrada'}</h2><p>{open ? `Sesión iniciada ${dateLabel(current.data?.apertura)}.` : 'Abre una sesión de caja para registrar ventas y movimientos.'}</p></div><span className={`cash-state-pill ${open ? 'pill-open' : 'pill-closed'}`}><i/>{open ? 'En operación' : 'Sin sesión activa'}</span></div>
      {open && <div className="metrics-grid cash-metrics"><Metric label="FONDO INICIAL" value={money(current.data?.fondoInicial)} note="Efectivo de apertura" icon="cash" color="blue"/><Metric label="EFECTIVO ESPERADO" value={money(current.data?.efectivoEsperado)} note="Corte proyectado al cierre" icon="trend" color="purple"/><Metric label="ÚLTIMO CORTE" value={current.data?.efectivoContado == null ? 'Pendiente' : money(current.data.efectivoContado)} note="Se completa al cerrar la caja" icon="arrow" color="green"/></div>}
    </>}
    <Panel title={admin ? 'Historial de cortes' : 'Mis cortes'} caption={admin ? 'Sesiones de caja del equipo' : 'Tus sesiones de caja finalizadas'}>
      {history.loading ? <Loading/> : history.error ? <ErrorBox message={history.error} onRetry={history.reload}/> : <DataTable columns={[{ key: 'id', label: 'SESIÓN', render: row => <b className="mono">#{row.id}</b> }, ...(admin ? [{ key: 'usuario', label: 'EMPLEADO', render: row => row.usuario?.nombre || row.usuario?.username || '—' }] : []), { key: 'apertura', label: 'APERTURA', render: row => dateLabel(row.apertura) }, { key: 'cierre', label: 'CIERRE', render: row => dateLabel(row.cierre) }, { key: 'fondoInicial', label: 'FONDO INICIAL', render: row => money(row.fondoInicial) }, { key: 'efectivoEsperado', label: 'ESPERADO', render: row => row.efectivoEsperado == null ? '—' : money(row.efectivoEsperado) }, { key: 'efectivoContado', label: 'CONTADO', render: row => row.efectivoContado == null ? '—' : money(row.efectivoContado) }, { key: 'estado', label: 'ESTADO', render: row => <span className={`stock-badge ${row.cierre ? 'stock-ok' : 'stock-low'}`}>{row.cierre ? 'Cerrada' : 'Abierta'}</span> }]} rows={history.data || []} emptyTitle="Sin cortes anteriores" emptyDetail="Al cerrar una sesión, su resumen aparecerá aquí."/>}
    </Panel>
    {modal && <Modal title={{ open: 'Abrir caja', in: 'Registrar entrada de efectivo', out: 'Registrar salida de efectivo', close: 'Realizar corte' }[modal]} onClose={() => setModal('')}><form className="stack-form" onSubmit={run}><Field label={modal === 'close' ? 'Efectivo contado' : modal === 'open' ? 'Fondo inicial' : 'Monto'}><Input type="number" min="0" step="0.01" value={amount} onChange={setAmount} required/></Field>{(modal === 'in' || modal === 'out') && <Field label="Motivo"><Input value={reason} onChange={setReason} maxLength={255} required placeholder="Describe el movimiento"/></Field>}<div className="modal-actions"><Button onClick={() => setModal('')}>Cancelar</Button><Button variant="primary" type="submit" disabled={busy}>{busy ? 'Procesando…' : 'Confirmar'}</Button></div></form></Modal>}
  </>
}
