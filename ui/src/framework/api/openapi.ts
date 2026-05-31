import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080';

export interface OpenApiSpec {
  paths: {
    [key: string]: {
      [method: string]: {
        operationId: string;
        requestBody?: {
          content: {
            'application/json': {
              schema: any;
            };
          };
        };
      };
    };
  };
  components?: {
    schemas?: {
      [key: string]: any;
    };
  };
}

export const fetchOpenApiSpec = async (): Promise<OpenApiSpec> => {
  const response = await axios.get(`${API_BASE_URL}/v3/api-docs`);
  return response.data;
};

export const resolveOperation = (spec: OpenApiSpec, operationId: string) => {
  for (const path of Object.keys(spec.paths)) {
    for (const method of Object.keys(spec.paths[path])) {
      const op = spec.paths[path][method];
      if (op.operationId === operationId) {
        let schema = op.requestBody?.content['application/json']?.schema;
        
        // Simple $ref resolution
        if (schema?.$ref) {
          const refPath = schema.$ref.replace('#/', '').split('/');
          let current: any = spec;
          for (const segment of refPath) {
            current = current?.[segment];
          }
          schema = current;
        }

        return {
          path,
          method,
          schema
        };
      }
    }
  }
  return null;
};
