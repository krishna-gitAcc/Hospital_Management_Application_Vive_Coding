import React from 'react';
import ReactDOM from 'react-dom/client';
import { ApolloProvider } from '@apollo/client';
import { ConfigProvider } from 'antd';
import ErrorBoundary from './components/common/ErrorBoundary';
import App from './App';
import { apolloClient } from './config/apollo';
import './index.css';

// React 18 - Concurrent rendering
const root = ReactDOM.createRoot(document.getElementById('root'));

root.render(
  <React.StrictMode>
    <ErrorBoundary>
      <ApolloProvider client={apolloClient}>
        <ConfigProvider>
          <App />
        </ConfigProvider>
      </ApolloProvider>
    </ErrorBoundary>
  </React.StrictMode>
);
