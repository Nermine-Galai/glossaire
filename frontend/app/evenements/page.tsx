"use client";
import {useState} from "react";
import Link from "next/link";
import {listerEvenements,listerTermes} from "@/lib/api";
import {Chargement,Entete,MessageErreur,dateLisible,useDonnees} from "@/components/UI";
export default function Evenements() {
 const [id,setId]=useState(""); const evenements=useDonnees(()=>listerEvenements(id||undefined),[id]); const termes=useDonnees(()=>listerTermes());
 return <><Entete surTitre="Journal du domaine" titre="Événements" texte="Historique des changements importants, du plus récent au plus ancien."/>
 <section className="panel"><div className="filters"><label>Terme<select value={id} onChange={e=>setId(e.target.value)}><option value="">Tous les termes</option>{termes.data?.map(t=><option value={t.id} key={t.id}>{t.nom} · {t.contexteId}</option>)}</select></label></div>
 <MessageErreur erreur={evenements.erreur||termes.erreur}/>{!evenements.data&&!evenements.erreur?<Chargement/>:evenements.data?.length===0?<p className="muted">Aucun événement.</p>:<div className="term-list">{evenements.data?.map(e=><div className="term-row" key={e.id}><div><span className="term-name">{e.type}</span><p>{termes.data?.some(t=>t.id===e.termeId)?<Link className="text-link" href={"/termes/"+e.termeId}>{termes.data?.find(t=>t.id===e.termeId)?.nom}</Link>:e.termeId}</p></div><span className="muted">{dateLisible(e.date)}</span></div>)}</div>}</section></>;
}
