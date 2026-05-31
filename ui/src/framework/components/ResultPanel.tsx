import React from 'react';
import { Info, Table as TableIcon, X, AlertCircle } from 'lucide-react';

interface ResultPanelProps {
  data: any;
  title?: string;
  displayType?: 'INFO' | 'TABLE' | 'ERROR';
  onClose: () => void;
  height?: number;
  onResizeStart?: (e: React.MouseEvent) => void;
}

const ResultPanel: React.FC<ResultPanelProps> = ({ data, title, displayType, onClose, height = 150, onResizeStart }) => {
  if (!data) return null;

  const isError = displayType === 'ERROR' || data.errorCode !== undefined || (typeof data === 'string' && data.startsWith('ERROR:'));
  const isTable = displayType === 'TABLE' || Array.isArray(data);
  const isInfo = displayType === 'INFO' || (!isError && !isTable);

  const getHeaderColor = () => {
    if (isError) return "#ef4444";
    if (isTable) return "#0ea5e9";
    return "#22c55e";
  };

  const getTitle = () => {
    if (title) return title;
    if (isError) return "Error Panel";
    if (isTable) return "Table Panel";
    return "Info Panel";
  };

  return (
    <div style={{
      position: 'fixed',
      bottom: 0,
      left: 0,
      width: '100vw',
      height: `${height}px`,
      background: '#fff',
      borderTop: `2px solid ${getHeaderColor()}`,
      boxShadow: '0 -4px 12px rgba(0,0,0,0.1)',
      zIndex: 1000,
      display: 'flex',
      flexDirection: 'column',
      fontSize: '13px',
      userSelect: 'none'
    }}>
      {/* Resizer Handle */}
      <div 
        onMouseDown={onResizeStart}
        style={{
          position: 'absolute',
          top: -3,
          left: 0,
          right: 0,
          height: '6px',
          cursor: 'ns-resize',
          zIndex: 1001,
          background: 'transparent'
        }}
      />
      
      <div style={{ 
        display: 'flex', 
        justifyContent: 'space-between', 
        alignItems: 'center', 
        padding: '5px 15px', 
        borderBottom: '1px solid #eee',
        background: '#f8fafc',
        cursor: 'default'
      }}>
        <h4 style={{ margin: 0, display: 'flex', alignItems: 'center', gap: '8px', color: getHeaderColor() }}>
          {isError ? <AlertCircle size={16} /> : (isTable ? <TableIcon size={16} /> : <Info size={16} />)}
          {getTitle()}
        </h4>
        <button onClick={onClose} style={{ 
          border: 'none', 
          background: 'none', 
          cursor: 'pointer', 
          color: '#64748b',
          display: 'flex',
          alignItems: 'center'
        }}>
          <X size={16} />
        </button>
      </div>

      <div style={{ flex: 1, overflowY: 'auto', padding: '10px 15px' }}>
        {isError && typeof data !== 'string' && (
          <div style={{ padding: '10px', background: '#fef2f2', border: '1px solid #fee2e2', borderRadius: '4px', color: '#991b1b' }}>
            <div style={{ fontWeight: 'bold' }}>{data.errorCode}</div>
            <div>{data.message}</div>
          </div>
        )}

        {isTable && Array.isArray(data) && (
          <div style={{ background: '#fff' }}>
            <table style={{ width: '100%', borderCollapse: 'collapse' }}>
              <thead>
                <tr style={{ background: '#f1f5f9', textAlign: 'left' }}>
                  {Object.keys(data[0] || {}).map(key => (
                    <th key={key} style={{ padding: '6px 10px', borderBottom: '1px solid #e2e8f0', fontWeight: 600 }}>{key}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {data.map((row: any, i: number) => (
                  <tr key={i} style={{ borderBottom: '1px solid #f8fafc' }}>
                    {Object.values(row).map((val: any, j: number) => (
                      <td key={j} style={{ padding: '6px 10px' }}>{String(val)}</td>
                    ))}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {isInfo && (
          <div style={{ 
            padding: '10px', 
            background: isError ? '#fef2f2' : '#f0fdf4', 
            border: `1px solid ${isError ? '#fee2e2' : '#dcfce7'}`, 
            borderRadius: '4px', 
            color: isError ? '#991b1b' : '#166534'
          }}>
            {typeof data === 'string' ? data : JSON.stringify(data, null, 2)}
          </div>
        )}
      </div>
    </div>
  );
};

export default ResultPanel;
