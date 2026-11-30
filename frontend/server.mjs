import http from 'node:http';
import {readFile} from 'node:fs/promises';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
const root=fileURLToPath(new URL('.',import.meta.url));
const types={'.html':'text/html','.js':'text/javascript','.css':'text/css','.svg':'image/svg+xml'};
const backend=new URL(process.env.API_ORIGIN || 'http://localhost:8080');
http.createServer(async(req,res)=>{
 try {
  const pathname=new URL(req.url,'http://localhost').pathname;
  if(/^\/(api|images)\//.test(pathname)){
   const upstream=http.request({hostname:backend.hostname,port:backend.port||80,path:req.url,method:req.method,headers:{...req.headers,host:backend.host}},r=>{res.writeHead(r.statusCode,r.headers);r.pipe(res)});
   upstream.on('error',()=>{res.writeHead(502,{'Content-Type':'application/json'});res.end(JSON.stringify({message:'暂时无法连接后端服务，请确认服务已启动后重试。'}))});
   req.pipe(upstream);return;
  }
  const file=path.resolve(root,'.'+decodeURIComponent(pathname==='/'?'/index.html':pathname));
  if(!file.startsWith(path.resolve(root)+path.sep)){res.writeHead(403);res.end();return}
  const data=await readFile(file);res.writeHead(200,{'Content-Type':(types[path.extname(file)]||'application/octet-stream')+'; charset=utf-8'});res.end(data);
 } catch {res.writeHead(404);res.end()}
}).listen(Number(process.env.PORT||5173),'127.0.0.1',()=>console.log('CampusCompass已启动，请打开 http://127.0.0.1:'+(process.env.PORT||5173)));
