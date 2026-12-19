import React from 'react';
import { createRoot } from 'react-dom/client';
import Chatbot from './components/Chatbot.jsx';

const el = document.createElement('div');
document.body.appendChild(el);
createRoot(el).render(<Chatbot />);