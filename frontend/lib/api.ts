import { mock } from "@/lib/mock";
import type { Terme, Contexte, Evenement, Erreur, Proposition, Modification, Filtres } from "@/types/glossaire";
const USE_MOCK = process.env.NEXT_PUBLIC_USE_MOCK === "true";
const URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api";
async function requete<T>(chemin:string, methode="GET", corps?:unknown): Promise<T> {
  let r:Response;
  try {
    r=await fetch(URL+chemin,{method:methode,headers:{"Content-Type":"application/json"},body:corps===undefined?undefined:JSON.stringify(corps),cache:"no-store"});
  } catch { throw {code:"RESEAU",message:"Impossible de joindre le serveur."} satisfies Erreur; }
  if(!r.ok) {
    const e=await r.json().catch(()=>null) as Partial<Erreur>|null;
    throw {code:e?.code || "HTTP",message:e?.message || "Une erreur est survenue."} satisfies Erreur;
  }
  if(r.status===204) return undefined as T;
  return r.json() as Promise<T>;
}
export function listerContextes():Promise<Contexte[]> { return USE_MOCK?mock.listerContextes():requete("/contextes"); }
export function listerTermes(f:Filtres={}):Promise<Terme[]> {
  if(USE_MOCK) return mock.listerTermes(f);
  const p=new URLSearchParams();
  Object.entries(f).forEach(([k,v])=>{if(v) p.set(k,v);});
  return requete("/termes"+(p.size?"?"+p:""));
}
export function trouverTerme(id:string):Promise<Terme> { return USE_MOCK?mock.trouverTerme(id):requete("/termes/"+encodeURIComponent(id)); }
export function proposerTerme(p:Proposition):Promise<Terme> { return USE_MOCK?mock.proposerTerme(p):requete("/termes","POST",p); }
export function modifierTerme(id:string,p:Modification):Promise<Terme> { return USE_MOCK?mock.modifierTerme(id,p):requete("/termes/"+encodeURIComponent(id),"PUT",p); }
export function validerTerme(id:string):Promise<Terme> { return USE_MOCK?mock.validerTerme(id):requete("/termes/"+encodeURIComponent(id)+"/valider","POST"); }
export function rendreObsolete(id:string):Promise<Terme> { return USE_MOCK?mock.rendreObsolete(id):requete("/termes/"+encodeURIComponent(id)+"/obsolete","POST"); }
export function supprimerTerme(id:string):Promise<void> { return USE_MOCK?mock.supprimerTerme(id):requete("/termes/"+encodeURIComponent(id),"DELETE"); }
export function trouverHomonymes(nom:string):Promise<Terme[]> { return USE_MOCK?mock.trouverHomonymes(nom):requete("/termes/homonymes?nom="+encodeURIComponent(nom)); }
export function listerEvenements(termeId?:string):Promise<Evenement[]> { return USE_MOCK?mock.listerEvenements(termeId):requete("/evenements"+(termeId?"?termeId="+encodeURIComponent(termeId):"")); }
