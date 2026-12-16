import {token} from './auth';
export const API=import.meta.env.VITE_API_URL || 'http://localhost:8081';
export type Community={id:number;name:string;description?:string};
export type Post={id:number;userId:number;communityId:number;title:string;content:string;createdAt?:string};
export async function api<T>(path:string,options:RequestInit={}):Promise<T>{
 const t=await token();const headers=new Headers(options.headers);if(t)headers.set('Authorization',`Bearer ${t}`);if(options.body)headers.set('Content-Type','application/json');
 const response=await fetch(`${API}${path}`,{...options,headers});if(!response.ok)throw new Error(`HTTP ${response.status}: ${response.statusText}`);return response.status===204?undefined as T:response.json() as Promise<T>;
}
