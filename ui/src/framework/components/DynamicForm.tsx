import React, { useState } from 'react';
import { Plus, Trash2, AlertCircle } from 'lucide-react';

interface DynamicFormProps {
  schema: any;
  spec: any;
  onSubmit: (data: any) => void;
  onCancel: () => void;
  title: string;
}

const DynamicForm: React.FC<DynamicFormProps> = ({ schema, spec, onSubmit, onCancel, title }) => {
  const [formData, setFormData] = useState<any>({});
  const [errors, setErrors] = useState<string[]>([]);

  const resolveRef = (ref: string) => {
    if (!ref || !spec) return null;
    const path = ref.replace('#/', '').split('/');
    let current = spec;
    for (const segment of path) {
      current = current?.[segment];
    }
    return current;
  };

  const handleChange = (name: string, value: any) => {
    setFormData((prev: any) => ({ ...prev, [name]: value }));
  };

  const handleArrayChange = (name: string, index: number, field: string, value: any) => {
    const currentArray = [...(formData[name] || [])];
    currentArray[index] = { ...currentArray[index], [field]: value };
    handleChange(name, currentArray);
  };

  const addArrayItem = (name: string) => {
    const currentArray = [...(formData[name] || [])];
    currentArray.push({});
    handleChange(name, currentArray);
  };

  const removeArrayItem = (name: string, index: number) => {
    const currentArray = [...(formData[name] || [])];
    currentArray.splice(index, 1);
    handleChange(name, currentArray);
  };

  const validate = () => {
    const newErrors: string[] = [];
    const required = schema?.required || [];
    
    required.forEach((field: string) => {
      const value = formData[field];
      const isEmpty = value === undefined || value === null || (typeof value === 'string' && value.trim() === '') || (Array.isArray(value) && value.length === 0);
      if (isEmpty) {
        newErrors.push(`Field "${field}" is required.`);
      }
    });

    // Deep validation for arrays if needed (optional based on UX preference)
    Object.keys(properties).forEach(key => {
      const prop = properties[key];
      if (prop.type === 'array' && formData[key]) {
        let itemSchema = prop.items;
        if (itemSchema.$ref) itemSchema = resolveRef(itemSchema.$ref);
        const itemRequired = itemSchema?.required || [];
        
        formData[key].forEach((item: any, index: number) => {
          itemRequired.forEach((reqField: string) => {
            const value = item[reqField];
            const isEmpty = value === undefined || value === null || (typeof value === 'string' && value.trim() === '');
            if (isEmpty) {
              newErrors.push(`${key}[${index}]: "${reqField}" is required.`);
            }
          });
        });
      }
    });

    setErrors(newErrors);
    return newErrors.length === 0;
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (validate()) {
      onSubmit(formData);
    }
  };

  const properties = schema?.properties || {};
  const requiredFields = new Set(schema?.required || []);

  return (
    <div style={{
      padding: '20px',
      background: '#fff',
      border: '1px solid #ccc',
      borderRadius: '8px',
      boxShadow: '0 4px 6px rgba(0,0,0,0.1)',
      minWidth: '400px',
      maxWidth: '500px',
      maxHeight: '80vh',
      overflowY: 'auto'
    }}>
      <h3 style={{ marginTop: 0, borderBottom: '1px solid #eee', paddingBottom: '10px' }}>{title}</h3>
      
      {errors.length > 0 && (
        <div style={{ 
          marginBottom: '15px', 
          padding: '10px', 
          background: '#fef2f2', 
          border: '1px solid #fee2e2', 
          borderRadius: '4px',
          color: '#991b1b',
          fontSize: '13px'
        }}>
          <div style={{ display: 'flex', alignItems: 'center', fontWeight: 'bold', marginBottom: '5px' }}>
            <AlertCircle size={14} style={{ marginRight: '5px' }} /> Please fix the following:
          </div>
          <ul style={{ margin: 0, paddingLeft: '20px' }}>
            {errors.map((err, i) => <li key={i}>{err}</li>)}
          </ul>
        </div>
      )}

      <form onSubmit={handleSubmit}>
        {Object.keys(properties).map((key) => {
          const prop = properties[key];
          const isRequired = requiredFields.has(key);
          
          if (prop.type === 'array') {
            let itemSchema = prop.items;
            if (itemSchema.$ref) {
              itemSchema = resolveRef(itemSchema.$ref);
            }
            const itemProperties = itemSchema?.properties || {};
            const itemRequired = new Set(itemSchema?.required || []);

            return (
              <div key={key} style={{ marginBottom: '20px', border: '1px solid #f1f5f9', padding: '10px', borderRadius: '4px' }}>
                <label style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '10px', fontWeight: 'bold' }}>
                  <span>
                    {key}
                    {isRequired && <span style={{ color: '#ef4444', marginLeft: '4px' }}>*</span>}
                  </span>
                  <button type="button" onClick={() => addArrayItem(key)} style={{ display: 'flex', alignItems: 'center', fontSize: '12px', cursor: 'pointer' }}>
                    <Plus size={14} /> Add
                  </button>
                </label>
                {(formData[key] || []).map((item: any, index: number) => (
                  <div key={index} style={{ marginBottom: '10px', padding: '10px', background: '#f8fafc', position: 'relative' }}>
                    <button 
                      type="button" 
                      onClick={() => removeArrayItem(key, index)}
                      style={{ position: 'absolute', right: '5px', top: '5px', color: '#ef4444', border: 'none', background: 'none', cursor: 'pointer' }}
                    >
                      <Trash2 size={14} />
                    </button>
                    {Object.keys(itemProperties).map((itemKey) => (
                      <div key={itemKey} style={{ marginBottom: '5px' }}>
                        <label style={{ fontSize: '12px', display: 'block' }}>
                          {itemKey}
                          {itemRequired.has(itemKey) && <span style={{ color: '#ef4444', marginLeft: '2px' }}>*</span>}
                        </label>
                        <input
                          type="text"
                          required={itemRequired.has(itemKey)}
                          style={{ width: '100%', padding: '4px', fontSize: '13px', border: '1px solid #cbd5e1' }}
                          value={item[itemKey] || ''}
                          onChange={(e) => handleArrayChange(key, index, itemKey, e.target.value)}
                        />
                      </div>
                    ))}
                  </div>
                ))}
              </div>
            );
          }

          return (
            <div key={key} style={{ marginBottom: '15px' }}>
              <label style={{ display: 'block', marginBottom: '5px', fontWeight: 'bold' }}>
                {key}
                {isRequired && <span style={{ color: '#ef4444', marginLeft: '4px' }}>*</span>}
              </label>
              <input
                type="text"
                required={isRequired}
                style={{ width: '100%', padding: '8px', boxSizing: 'border-box', border: '1px solid #cbd5e1', borderRadius: '4px' }}
                value={formData[key] || ''}
                onChange={(e) => handleChange(key, e.target.value)}
                placeholder={prop.example || ''}
              />
            </div>
          );
        })}
        <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '10px', marginTop: '20px', borderTop: '1px solid #eee', paddingTop: '15px' }}>
          <button type="button" onClick={onCancel} style={{ padding: '8px 16px', cursor: 'pointer', border: '1px solid #ccc', borderRadius: '4px', background: '#fff' }}>
            Cancel
          </button>
          <button type="submit" style={{
            padding: '8px 16px',
            background: '#0ea5e9',
            color: '#fff',
            border: 'none',
            borderRadius: '4px',
            cursor: 'pointer',
            fontWeight: 'bold'
          }}>
            Submit Action
          </button>
        </div>
      </form>
    </div>
  );
};

export default DynamicForm;
