import Keycloak from 'keycloak-js';
export const auth=new Keycloak({url:import.meta.env.VITE_KEYCLOAK_URL||'http://localhost:8080',realm:import.meta.env.VITE_KEYCLOAK_REALM||'teddit',clientId:import.meta.env.VITE_KEYCLOAK_CLIENT_ID||'teddit-frontend'});
let startup:Promise<boolean>|undefined;
export const initAuth=()=>startup??=auth.init({onLoad:'check-sso',pkceMethod:'S256',checkLoginIframe:false}).catch(()=>false);
export async function request<T>(path:string,options:RequestInit={}):Promise<T>{
 const headers=new Headers(options.headers);headers.set('Accept','application/json');
 if(options.body)headers.set('Content-Type','application/json');
 if(auth.authenticated){await auth.updateToken(30);if(auth.token)headers.set('Authorization',`Bearer ${auth.token}`)}
 let response:Response;
 try{response=await fetch((import.meta.env.VITE_API_URL||'http://localhost:8081')+path,{...options,headers})}catch{throw new Error('Impossibile contattare Spring Boot. Controlla la porta 8081 e la configurazione CORS.')}
 if(!response.ok){let message=`HTTP ${response.status}`;try{const data=await response.json();message=data.error||data.message||message}catch{}throw new Error(message)}
 if(response.status===204)return undefined as T;
 return response.json() as Promise<T>;
}
export type Community={id:number;name:string;description?:string;createdAt?:string};
export type Post={id:number;userId:number;communityId:number;title:string;content:string;createdAt?:string;updatedAt?:string};
export type Comment={id:number;userId:number;postId:number;content:string;createdAt?:string};
export type MemberPage={totalElements:number;content:unknown[]};
export type VoteResponse={value:number;score:number};
