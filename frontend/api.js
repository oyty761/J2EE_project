export const session=Vue.reactive({token:localStorage.getItem('campus.token')||''});
export function setToken(token=''){session.token=token;localStorage.setItem('campus.token',token)}
export async function api(path,method='GET',body){
 const headers={};if(session.token) headers.Authorization='Bearer '+session.token;
 if(body) headers['Content-Type']='application/json';
 const response=await fetch('/api'+path,{method,headers,body:body?JSON.stringify(body):undefined});
 const result=await response.json().catch(()=>({message:'服务响应异常，请重试'}));
 if(!response.ok||result.code!==200){if(response.status===401||result.code===401)setToken();throw Error(result.message||'请求失败')}
 return result.data;
}
export const labels={upcoming:'即将开始',ongoing:'进行中',ended:'已结束'};
