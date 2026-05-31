import { Client } from '@stomp/stompjs';

const WS_URL = 'ws://localhost:8080/ws';

export const createStompClient = (onMessage: (message: any) => void) => {
  const client = new Client({
    brokerURL: WS_URL,
    onConnect: () => {
      console.log('Connected to WebSocket');
      client.subscribe('/topic/flow-updates', (message) => {
        onMessage(JSON.parse(message.body));
      });
    },
    onStompError: (frame) => {
      console.error('STOMP error', frame);
    },
  });

  return client;
};
