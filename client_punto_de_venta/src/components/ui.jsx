import { useState } from 'react'

export function Icon({ name, size = 20 }) {
  const paths = {
    grid: <><rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/></>,
    cart: <><circle cx="9" cy="21" r="1"/><circle cx="20" cy="21" r="1"/><path d="M1 1h4l2.7 13.4a2 2 0 0 0 2 1.6h9.7a2 2 0 0 0 2-1.6L23 6H6"/></>,
    box: <><path d="m12 3 9 5-9 5-9-5 9-5Z"/><path d="m3 8 9 5 9-5M3 8v10l9 5 9-5V8M12 13v10"/></>,
    bars: <><path d="M3 3v18h18M18 17V9M13 17V5M8 17v-3"/></>,
    users: <><path d="M16 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2M10 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8ZM20 8v6m3-3h-6"/></>,
    cash: <><rect x="2" y="5" width="20" height="14" rx="2"/><path d="M2 10h20M7 15h2m6 0h2"/></>,
    chart: <><path d="M3 3v18h18M18 17V9M13 17V5M8 17v-3"/></>,
    bottle: <><path d="M9 3h6v4l2 2v11a2 2 0 0 1-2 2H9a2 2 0 0 1-2-2V9l2-2V3Zm0 4h6M7 12h10"/></>,
    search: <><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></>,
    plus: <><path d="M12 5v14m-7-7h14"/></>,
    close: <><path d="m18 6-12 12M6 6l12 12"/></>,
    arrow: <><path d="M5 12h14m-7-7 7 7-7 7"/></>,
    logout: <><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4m7 14 5-5-5-5m5 5H9"/></>,
    receipt: <><path d="M4 2v20l4-2 4 2 4-2 4 2V2l-4 2-4-2-4 2-4-2Z"/><path d="M8 9h8m-8 4h8"/></>,
    menu: <><path d="M3 6h18M3 12h18M3 18h18"/></>,
    trend: <><path d="m3 17 6-6 4 4 8-8"/><path d="M15 7h6v6"/></>
  }
  return <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{paths[name] || paths.grid}</svg>
}

export function Modal({ title, onClose, children, wide = false }) {
  return <div className="modal-backdrop" onMouseDown={e => e.target === e.currentTarget && onClose()}><section className={`modal ${wide ? 'modal-wide' : ''}`} role="dialog" aria-modal="true" aria-label={title}><header className="modal-head"><div><span className="eyebrow">PUNTO DE VENTA</span><h2>{title}</h2></div><button className="icon-button" onClick={onClose} aria-label="Cerrar"><Icon name="close"/></button></header>{children}</section></div>
}

export function Toast({ message, type = 'success', onClose }) {
  if (!message) return null
  return <div className={`toast toast-${type}`} role="status"><span className="toast-mark">{type === 'error' ? '!' : '✓'}</span>{message}<button onClick={onClose} aria-label="Cerrar aviso"><Icon name="close" size={16}/></button></div>
}

export function Empty({ title = 'Todavía no hay registros', detail = 'Cuando existan datos aparecerán aquí.' }) {
  return <div className="empty"><span className="empty-icon"><Icon name="box" size={25}/></span><strong>{title}</strong><p>{detail}</p></div>
}
