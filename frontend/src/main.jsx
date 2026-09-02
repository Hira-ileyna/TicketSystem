import React from 'react';
import ReactDOM from 'react-dom/client';
import App from './App';
import './index.css';

// EN: React application entry point / TR: React uygulamasının giriş noktası
ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
);
