import { useEffect, useState } from 'react'
import { get, post, put, patch } from '../../services/api'
import { Icon, Modal } from '../../components/ui'
import { PageHead, Button, Panel, DataTable, Field, Input, Select, useLoad, Status, SearchBox, Loading, ErrorBox, money, dateLabel, today, startMonth, errText } from '../../app/shared'

export function Dashboard({onNavigate,user}) {
 const admin=user?.rol==='ADMINISTRADOR'
 const sales=useLoad(()=>get(admin?'/ventas':'/ventas/mias'),[admin]), stock=useLoad(()=>get('/inventario'),[]), cash=useLoad(()=>get('/caja/actual').catch(()=>null),[])
 const products=stock.data||[], salesList=sales.data||[], low=products.filter(p=>Number(p.existencia)<=Number(p.stockMinimo)).length
 const todaySales=salesList.filter(s=>String(s.fecha||'').slice(0,10)===today()), total=todaySales.reduce((a,s)=>a+Number(s.total||0),0)
 useEffect(()=>{const refresh=()=>{sales.reload();stock.reload();cash.reload()};window.addEventListener('pv:sale-created',refresh);return()=>window.removeEventListener('pv:sale-created',refresh)},[sales.reload,stock.reload,cash.reload])
 return <><PageHead title="Resumen" subtitle={new Date().toLocaleDateString('es-MX',{day:'numeric',month:'long',year:'numeric'})}><Button variant="primary" icon="cart" onClick={()=>onNavigate('pos')}>Nueva venta</Button></PageHead><div className="metrics-grid"><Metric label="VENTAS DE HOY" value={money(total)} note={`${todaySales.length} transacciones`} icon="trend" color="purple"/><Metric label="PRODUCTOS" value={products.length} note="En tu catálogo" icon="box" color="blue"/><Metric label="STOCK BAJO" value={low} note={low?'Requieren atención':'Todo en niveles óptimos'} icon="bars" color={low?'orange':'green'}/><Metric label="ESTADO DE CAJA" value={cash.data?'Abierta':'Cerrada'} note={cash.data?'En operación':'Abre caja para comenzar'} icon="cash" color={cash.data?'green':'slate'}/></div><div className="dashboard-grid"><Panel title="Actividad reciente" caption="Últimas operaciones" action={<button className="text-link" onClick={()=>onNavigate('sales')}>Ver todas <Icon name="arrow" size={14}/></button>}><DataTable columns={[{key:'id',label:'FOLIO',render:r=><b className="mono">#{r.id}</b>},{key:'fecha',label:'FECHA',render:r=>dateLabel(r.fecha)},{key:'total',label:'TOTAL',render:r=><b>{money(r.total)}</b>}]} rows={[...salesList].sort((a,b)=>new Date(b.fecha)-new Date(a.fecha)||Number(b.id)-Number(a.id)).slice(0,5)} emptyTitle="Aún no hay ventas" emptyDetail="Las ventas aparecerán aquí."/></Panel></div></>
}
function Metric({label,value,note,icon,color}) { return <article className="metric-card"><div className="metric-top"><span>{label}</span><span className={`metric-icon metric-${color}`}><Icon name={icon} size={18}/></span></div><strong>{value}</strong><small>{note}</small></article> }

