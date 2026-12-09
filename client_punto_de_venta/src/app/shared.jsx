import { useCallback, useEffect, useState } from 'react'
import { get } from '../services/api'
import { Icon, Empty } from '../components/ui'
export const money = value => new Intl.NumberFormat('es-MX',{style:'currency',currency:'MXN'}).format(Number(value||0))
export const dateLabel = value => value ? new Date(value).toLocaleString('es-MX',{dateStyle:'medium',timeStyle:'short'}) : '—'
export const today = () => { const date = new Date(); return `${date.getFullYear()}-${String(date.getMonth()+1).padStart(2,'0')}-${String(date.getDate()).padStart(2,'0')}` }
export const startMonth = () => `${today().slice(0,8)}01`
export const errText = error => error?.message || 'Ocurrió un error al procesar la solicitud.'

export function PageHead({eyebrow='PANEL DE CONTROL',title,subtitle,action,children}) { return <div className="page-head"><div><span className="eyebrow">{eyebrow}</span><h1>{title}</h1><p>{subtitle}</p></div><div className="page-actions">{children}{action}</div></div> }
export function Metric({label,value,note,icon,color}) { return <article className="metric-card"><div className="metric-top"><span>{label}</span><span className={`metric-icon metric-${color}`}><Icon name={icon} size={18}/></span></div><strong>{value}</strong><small>{note}</small></article> }
export function Button({children,onClick,variant='secondary',icon,disabled=false,type='button'}) { return <button type={type} onClick={onClick} disabled={disabled} className={`button button-${variant}`}>{icon&&<Icon name={icon} size={17}/>}<span>{children}</span></button> }
export function Panel({title,caption,action,children,className=''}) { return <section className={`panel ${className}`}><div className="panel-head"><div><h2>{title}</h2>{caption&&<p>{caption}</p>}</div>{action}</div>{children}</section> }
export function DataTable({columns,rows,emptyTitle,emptyDetail}) {
  const [pageSize,setPageSize]=useState(10)
  const [pageState,setPageState]=useState({key:'',index:0})
  if(!rows?.length)return <Empty title={emptyTitle} detail={emptyDetail}/>
  const rowKey=rows.map((row,index)=>row.id??row.detalleId??index).join('|')
  const viewKey=`${pageSize}:${rowKey}`
  const pageCount=Math.ceil(rows.length/pageSize)
  const page=pageState.key===viewKey?pageState.index:0
  const visibleRows=rows.slice(page*pageSize,(page+1)*pageSize)
  const start=page*pageSize+1
  const end=Math.min((page+1)*pageSize,rows.length)
  function goTo(nextPage){setPageState({key:viewKey,index:Math.max(0,Math.min(nextPage,pageCount-1))})}
  return <><div className="table-scroll"><table><thead><tr>{columns.map(c=><th key={c.key}>{c.label}</th>)}</tr></thead><tbody>{visibleRows.map((r,i)=><tr key={r.id??r.detalleId??start+i-1}>{columns.map(c=><td key={c.key}>{c.render?c.render(r):r[c.key]??'—'}</td>)}</tr>)}</tbody></table></div><nav className="table-pagination" aria-label="Paginación de tabla"><span className="table-page-summary" aria-live="polite">{start}–{end} de {rows.length}</span><label className="table-page-size">Filas por página<select aria-label="Filas por página" value={pageSize} onChange={event=>{setPageSize(Number(event.target.value));setPageState({key:'',index:0})}}><option value="10">10</option><option value="25">25</option><option value="50">50</option></select></label><div className="table-page-controls"><button type="button" onClick={()=>goTo(page-1)} disabled={page===0} aria-label="Página anterior">Anterior</button><span>Página {page+1} de {pageCount}</span><button type="button" onClick={()=>goTo(page+1)} disabled={page>=pageCount-1} aria-label="Página siguiente">Siguiente</button></div></nav></>
}
export function Field({label,children,hint}) { return <label className="field"><span>{label}</span>{children}{hint&&<small>{hint}</small>}</label> }
export function Input({value,onChange,type='text',placeholder='',required=false,min,max,step,maxLength,onKeyDown,autoComplete}) { return <input type={type} value={value??''} onChange={e=>onChange(e.target.value)} onKeyDown={onKeyDown} placeholder={placeholder} required={required} min={min} max={max} step={step} maxLength={maxLength} autoComplete={autoComplete}/> }
export function Select({value,onChange,options,placeholder,required=false}) { return <select value={value??''} onChange={e=>onChange(e.target.value)} required={required}><option value="">{placeholder||'Selecciona una opción'}</option>{options.map(o=><option value={o.value} key={o.value}>{o.label}</option>)}</select> }
export function useLoad(loader, deps=[]) { const [data,setData]=useState(null),[loading,setLoading]=useState(true),[error,setError]=useState(''); const reload=useCallback(async()=>{setLoading(true);setError('');try{setData(await loader())}catch(e){setError(errText(e))}finally{setLoading(false)}},deps); useEffect(()=>{reload()},[reload]); return {data,loading,error,reload} }
export function Status({active}) { return <span className={`status ${active?'status-good':'status-off'}`}><i/>{active?'Activo':'Inactivo'}</span> }
export function SearchBox({value,onChange,placeholder='Buscar…',onKeyDown,autoFocus}) { return <label className="search-box"><Icon name="search" size={17}/><input value={value} onChange={e=>onChange(e.target.value)} onKeyDown={onKeyDown} autoFocus={autoFocus} placeholder={placeholder}/></label> }
export function Loading() { return <div className="loading"><span className="spinner"/>Cargando datos…</div> }
export function ErrorBox({message,onRetry}) { return <div className="error-box"><div><b>No pudimos cargar esta sección</b><p>{message}</p></div><Button onClick={onRetry}>Reintentar</Button></div> }

