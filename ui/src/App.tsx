import React, { useEffect, useState, useCallback, useRef, useMemo } from 'react';
import {
  ReactFlow,
  Background,
  Controls,
  Panel,
  Node as FlowNode,
  Edge as FlowEdge,
  applyNodeChanges,
  applyEdgeChanges,
  OnNodesChange,
  OnEdgesChange,
} from '@xyflow/react';
import axios from 'axios';
import '@xyflow/react/dist/style.css';
import { fetchOpenApiSpec, OpenApiSpec, resolveOperation } from './framework/api/openapi';
import { createStompClient } from './framework/api/websocket';
import DynamicForm from './framework/components/DynamicForm';
import ResultPanel from './framework/components/ResultPanel';
import DataProductNode from './framework/components/DataProductNode';
import EventNode from './framework/components/EventNode';

const API_BASE_URL = 'http://localhost:8080';
const FLOW_PATH = process.env.REACT_APP_FLOW_PATH || '/flow';

const App: React.FC = () => {
  const [nodes, setNodes] = useState<FlowNode[]>([]);
  const [edges, setEdges] = useState<FlowEdge[]>([]);
  const [spec, setSpec] = useState<OpenApiSpec | null>(null);
  const [activeForm, setActiveForm] = useState<{ nodeId: string; operationId: string; schema: any } | null>(null);
  const [resultHistory, setResultHistory] = useState<Record<string, { data: any; title?: string; type?: 'INFO' | 'TABLE' | 'ERROR' }>>({});
  const [activeResult, setActiveResult] = useState<{ data: any; title?: string; type?: 'INFO' | 'TABLE' | 'ERROR' } | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [panelHeight, setPanelHeight] = useState(150);
  const [isResizing, setIsResizing] = useState(false);

  const stompClientRef = useRef<any>(null);

  const handleMouseDown = (e: React.MouseEvent) => {
    e.preventDefault();
    setIsResizing(true);
  };

  const handleMouseMove = useCallback((e: MouseEvent) => {
    if (!isResizing) return;
    const newHeight = window.innerHeight - e.clientY;
    if (newHeight > 100 && newHeight < window.innerHeight * 0.8) {
      setPanelHeight(newHeight);
    }
  }, [isResizing]);

  const handleMouseUp = useCallback(() => {
    setIsResizing(false);
  }, []);

  useEffect(() => {
    if (isResizing) {
      window.addEventListener('mousemove', handleMouseMove);
      window.addEventListener('mouseup', handleMouseUp);
    } else {
      window.removeEventListener('mousemove', handleMouseMove);
      window.removeEventListener('mouseup', handleMouseUp);
    }
    return () => {
      window.removeEventListener('mousemove', handleMouseMove);
      window.removeEventListener('mouseup', handleMouseUp);
    };
  }, [isResizing, handleMouseMove, handleMouseUp]);

  const nodeTypes = useMemo(() => ({
    'DATA_PRODUCT': DataProductNode,
    'EVENT': EventNode,
  }), []);

  const onNodesChange: OnNodesChange = useCallback(
    (changes) => setNodes((nds) => applyNodeChanges(changes, nds)),
    []
  );

  const onEdgesChange: OnEdgesChange = useCallback(
    (changes) => setEdges((eds) => applyEdgeChanges(changes, eds)),
    []
  );

  const fetchFlow = useCallback(async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}${FLOW_PATH}`);
      const { nodes: backendNodes, edges: backendEdges } = response.data;

      const flowNodes: FlowNode[] = backendNodes.map((node: any) => ({
        id: node.id,
        data: { label: node.label, type: node.type, stereotype: node.stereotype, operationId: node.operationId },
        position: { x: node.x, y: node.y },
        type: node.type === 'DATA_PRODUCT' ? 'DATA_PRODUCT' : (node.type === 'EVENT' ? 'EVENT' : 'default'),
        style: (node.type !== 'DATA_PRODUCT' && node.type !== 'EVENT') ? {
          background: node.type === 'MANUAL' ? '#fff' : '#f8fafc',
          border: `2px solid ${node.type === 'MANUAL' ? '#f59e0b' : '#64748b'}`,
          borderRadius: '8px',
          padding: '15px',
          minWidth: '150px',
          textAlign: 'center' as const,
        } : {},
      }));

      const flowEdges: FlowEdge[] = backendEdges.map((edge: any) => ({
        id: edge.id,
        source: edge.source,
        target: edge.target,
        type: 'smoothstep',
        animated: false,
        style: { stroke: '#b1b1b7', strokeWidth: 2 },
      }));

      setNodes(flowNodes);
      setEdges(flowEdges);
    } catch (error) {
      console.error('Failed to fetch flow:', error);
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchFlow();
    fetchOpenApiSpec().then(setSpec).catch(console.error);

    const client = createStompClient((event) => {
      if (event.type === 'NODE_STATE') {
        setNodes((nds) =>
          nds.map((node) => {
            if (node.id === event.source) {
              return {
                ...node,
                data: { ...node.data, status: event.status },
                style: {
                  ...node.style,
                  background: event.status === 'STARTED' ? '#dcfce7' : node.style?.background,
                  borderColor: event.status === 'STARTED' ? '#22c55e' : node.style?.borderColor,
                },
              };
            }
            return node;
          })
        );

        if (event.status === 'STARTED') {
          setEdges((eds) =>
            eds.map((edge) => {
              if (edge.target === event.source) {
                return { ...edge, animated: true, style: { ...edge.style, stroke: '#22c55e' } };
              }
              return edge;
            })
          );
        }
      }

      if (event.type === 'ACTION_RESULT') {
        if (event.result) {
          const newResult = { data: event.result, title: event.sourceLabel, type: event.displayType };
          setResultHistory((prev) => ({ ...prev, [event.source]: newResult }));
          setActiveResult(newResult);
        }

        setEdges((eds) =>
          eds.map((edge) => {
            if (edge.target === event.source) {
              return { ...edge, animated: false, style: { ...edge.style, stroke: '#b1b1b7' } };
            }
            return edge;
          })
        );

        setNodes((nds) =>
          nds.map((node) => {
            if (node.id === event.source) {
              const isManual = node.data.type === 'MANUAL' || (node.data.type === 'DATA_PRODUCT' && node.data.operationId);
              return {
                ...node,
                data: { ...node.data, status: 'COMPLETED' },
                style: {
                  ...node.style,
                  background: isManual ? '#fff' : '#f8fafc',
                  borderColor: node.data.type === 'MANUAL' ? '#f59e0b' : (node.data.type === 'DATA_PRODUCT' ? '#3b82f6' : '#64748b'),
                },
              };
            }
            return node;
          })
        );
      }
    });

    client.activate();
    stompClientRef.current = client;

    return () => {
      client.deactivate();
    };
  }, [fetchFlow]);

  const onNodeClick = (_: any, node: FlowNode) => {
    const isInteractive = node.data.type === 'MANUAL' || (node.data.type === 'DATA_PRODUCT' && node.data.operationId);
    
    if (isInteractive && node.data.operationId && spec) {
      const operation = resolveOperation(spec, node.data.operationId as string);
      if (operation) {
        setActiveForm({
          nodeId: node.id,
          operationId: node.data.operationId as string,
          schema: operation.schema,
        });
      }
    }
  };

  const handleFormSubmit = async (data: any) => {
    if (!activeForm || !spec) return;

    const operation = resolveOperation(spec, activeForm.operationId);
    if (!operation) return;

    try {
      await axios.post(`${API_BASE_URL}${operation.path}`, data);
      setActiveForm(null);
    } catch (error) {
      console.error('Failed to submit action:', error);
      alert('Action submission failed');
    }
  };

  const onNodeMouseEnter = (_: any, node: FlowNode) => {
    if (resultHistory[node.id]) {
      setActiveResult(resultHistory[node.id]);
    }
  };

  const onNodeMouseLeave = () => {
    // Optional: could keep the last hovered result
  };

  return (
    <div style={{ width: '100vw', height: '100vh' }}>
      <ReactFlow
        nodes={nodes}
        edges={edges}
        nodeTypes={nodeTypes}
        onNodesChange={onNodesChange}
        onEdgesChange={onEdgesChange}
        onNodeClick={onNodeClick}
        onNodeMouseEnter={onNodeMouseEnter}
        onNodeMouseLeave={onNodeMouseLeave}
        fitView
      >
        <Background />
        <Controls />
        <Panel position="top-right">
          <div style={{ padding: '10px', background: '#fff', border: '1px solid #ccc', borderRadius: '4px' }}>
            {isLoading ? 'Loading Flow...' : 'Flowsim'}
          </div>
        </Panel>
        
        {activeForm && (
          <Panel position="top-center">
            <DynamicForm
              title={`Manual Action: ${activeForm.operationId}`}
              schema={activeForm.schema}
              spec={spec}
              onSubmit={handleFormSubmit}
              onCancel={() => setActiveForm(null)}
            />
          </Panel>
        )}

        {activeResult && (
          <ResultPanel
            data={activeResult.data}
            title={activeResult.title}
            displayType={activeResult.type}
            onClose={() => setActiveResult(null)}
            height={panelHeight}
            onResizeStart={handleMouseDown}
          />
        )}
      </ReactFlow>
    </div>
  );
};

export default App;
