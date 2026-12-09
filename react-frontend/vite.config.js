// COMP303-001 | Student name(s): TODO | Student number(s): TODO | Submission date: TODO
import {defineConfig} from 'vite';
export default defineConfig({server:{port:5173,proxy:{'/api':{target:'http://localhost:8082',changeOrigin:true}}},preview:{port:4173,proxy:{'/api':{target:'http://localhost:8082',changeOrigin:true}}}});