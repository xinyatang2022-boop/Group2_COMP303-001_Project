// COMP303-001 | Student name(s): Mikias Gifiom, Troy Simpson, Xinya Tang, Reinaldo Pang Wei Zhu | Submission date: 2026-12-09
import { defineConfig } from 'vite';
export default defineConfig({ server: { port: 5173, proxy: { '/api': { target: 'http://localhost:8082', changeOrigin: true } } }, preview: { port: 4173, proxy: { '/api': { target: 'http://localhost:8082', changeOrigin: true } } } });