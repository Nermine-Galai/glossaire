"use client";
import type {StatutTerme,Erreur} from "@/types/glossaire";
import {useEffect,useState} from "react";
export function BadgeStatut({statut}:{statut:StatutTerme}) { return <span className={"badge "+statut.toLowerCase()}>{statut}</span>; }
const messages:Record<string,string>={
 NOM_INVALIDE:"Le nom doit contenir de 2 à 50 lettres, espaces, tirets ou apostrophes.",
 DEFINITION_INVALIDE:"La définition doit contenir de 10 à 500 caractères.",
 TERME_DEJA_EXISTANT:"Ce terme existe déjà dans ce contexte.",
 TRANSITION_INTERDITE:"Ce terme ne peut pas être validé dans son état actuel.",
 EXEMPLE_REQUIS:"Ajoutez au moins un exemple avant de valider ce terme.",
 TERME_OBSOLETE:"Un terme obsolète ne peut plus être modifié.",
 SUPPRESSION_INTERDITE:"Seul un terme proposé peut être supprimé.",
 TERME_INTROUVABLE:"Ce terme est introuvable.",
 CONTEXTE_INTROUVABLE:"Ce contexte est introuvable.",
 CODE_CONTEXTE_INVALIDE:"Le code du contexte est invalide.",
 CONTEXTE_DEJA_EXISTANT:"Ce contexte existe déjà.",
 CONTEXTE_INVALIDE:"Les informations du contexte sont invalides."
};
export function MessageErreur({erreur}:{erreur:unknown}) {
 if(!erreur) return null;
 const e=erreur as Partial<Erreur>;
 return <div role="alert" className="error">{messages[e.code||""]||e.message||"Une erreur est survenue."}</div>;
}
export function useDonnees<T>(charger:()=>Promise<T>, deps:unknown[]=[]) {
 const [resultat,setResultat]=useState<{cle:string;data?:T;erreur?:unknown}>();
 const [revision,setRevision]=useState(0);
 const cle=JSON.stringify([deps,revision]);
 useEffect(()=>{
  let actif=true;
  charger().then(data=>{if(actif)setResultat({cle,data});},erreur=>{if(actif)setResultat({cle,erreur});});
  return ()=>{actif=false;};
  // La clé représente les paramètres de la requête.
  // eslint-disable-next-line react-hooks/exhaustive-deps
 },[cle]);
 return {data:resultat?.cle===cle?resultat.data:undefined,
         erreur:resultat?.cle===cle?resultat.erreur:undefined,
         recharger:()=>setRevision(n=>n+1)};
}
export function Entete({surTitre,titre,texte,children}:{surTitre:string;titre:string;texte:string;children?:React.ReactNode}) {
 return <section className="heading"><div><div className="eyebrow">{surTitre}</div><h1>{titre}</h1><p>{texte}</p></div>{children}</section>;
}
export function Chargement() {return <p className="muted" role="status">Chargement…</p>;}
export function dateLisible(s:string) {return new Date(s).toLocaleString("fr-FR",{dateStyle:"medium",timeStyle:"short"});}
