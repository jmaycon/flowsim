import React from 'react';
import { Handle, Position } from '@xyflow/react';
import { Layers } from 'lucide-react';

const DataProductNode = ({ data }: any) => {
  const isManual = !!data.operationId;
  const isStarted = data.status === 'STARTED';

  return (
    <div style={{
      background: isStarted ? '#dcfce7' : (isManual ? '#fff' : '#eff6ff'),
      border: `2px solid ${isStarted ? '#22c55e' : (isManual ? '#f59e0b' : '#3b82f6')}`,
      borderRadius: '12px',
      padding: '12px',
      minWidth: '160px',
      boxShadow: '0 4px 6px -1px rgb(0 0 0 / 0.1)',
      textAlign: 'center',
      position: 'relative',
      cursor: isManual ? 'pointer' : 'default',
      transition: 'background 0.3s, border-color 0.3s'
    }}>
      <Handle type="target" position={Position.Top} style={{ background: isStarted ? '#22c55e' : (isManual ? '#f59e0b' : '#3b82f6') }} />
      
      <div style={{ 
        fontSize: '9px', 
        fontWeight: 'bold', 
        color: isStarted ? '#166534' : (isManual ? '#f59e0b' : '#3b82f6'), 
        textTransform: 'uppercase', 
        marginBottom: '6px',
        letterSpacing: '0.05em'
      }}>
        {data.stereotype || '<<data product>>'}
      </div>

      <div style={{ 
        display: 'flex', 
        flexDirection: 'column',
        alignItems: 'center', 
        justifyContent: 'center', 
        gap: '6px' 
      }}>
        <div style={{
          background: isStarted ? '#f0fdf4' : (isManual ? '#fffbeb' : '#dbeafe'),
          padding: '8px',
          borderRadius: '50%',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center'
        }}>
          <Layers size={20} color={isStarted ? '#16a34a' : (isManual ? '#d97706' : '#1d4ed8')} />
        </div>
        <div style={{ fontWeight: 'bold', fontSize: '13px', color: isStarted ? '#14532d' : (isManual ? '#92400e' : '#1e3a8a') }}>{data.label}</div>
      </div>

      <Handle type="source" position={Position.Bottom} style={{ background: isStarted ? '#22c55e' : (isManual ? '#f59e0b' : '#3b82f6') }} />
      
      {/* Decorative side bars to simulate a 'topic' stack feel */}
      <div style={{ position: 'absolute', left: '-4px', top: '25%', bottom: '25%', width: '4px', background: isStarted ? '#22c55e' : (isManual ? '#f59e0b' : '#3b82f6'), borderRadius: '2px' }} />
      <div style={{ position: 'absolute', right: '-4px', top: '25%', bottom: '25%', width: '4px', background: isStarted ? '#22c55e' : (isManual ? '#f59e0b' : '#3b82f6'), borderRadius: '2px' }} />
    </div>
  );
};

export default DataProductNode;
