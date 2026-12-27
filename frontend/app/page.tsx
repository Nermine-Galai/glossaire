"use client";
import {useState} from "react";
import Link from "next/link";
import {listerTermes,listerContextes} from "@/lib/api";
import type {StatutTerme} from "@/types/glossaire";
import {BadgeStatut,Entete,MessageErreur,Chargement,useDonnees} from "@/components/UI";
export default function Accueil() {
 const [q,setQ]=useState(""); const [contexteId,setContexte]=useState(""); const [statut,setStatut]=useState<StatutTerme|"">("");
 const termes=useDonnees(()=>listerTermes({q,contexteId,statut}),[q,contexteId,statut]);
 const contextes=useDonnees(listerContextes);
 const nomContexte=(id:string)=>contextes.data?.find(c=>c.id===id)?.nom||id;
 return <><Entete surTitre="Vocabulaire métier" titre="Termes" texte="Consultez le vocabulaire officiel de chaque contexte."><Link className="button" href="/termes/nouveau">Proposer un terme</Link></Entete>
 <section className="panel"><div className="filters"><label>Rechercher par nom<input placeholder="Ex. Cargo" value={q} onChange={e=>setQ(e.target.value)}/></label>
 <label>Contexte<select value={contexteId} onChange={e=>setContexte(e.target.value)}><option value="">Tous les contextes</option>{contextes.data?.map(c=><option key={c.id} value={c.id}>{c.nom}</option>)}</select></label>
 <label>Statut<select value={statut} onChange={e=>setStatut(e.target.value as StatutTerme|"")}><option value="">Tous les statuts</option>{["PROPOSE","VALIDE","OBSOLETE"].map(s=><option key={s}>{s}</option>)}</select></label></div>
 <MessageErreur erreur={contextes.erreur||termes.erreur}/>{!termes.data&&!termes.erreur?<Chargement/>:termes.data?.length===0?<p className="muted">Aucun terme ne correspond aux filtres.</p>:<div className="term-list">{termes.data?.map(t=><Link className="term-row" key={t.id} href={"/termes/"+t.id}><div><span className="term-name">{t.nom}</span><p>{t.definition}</p></div><div className="row-meta"><span className="context-tag">{nomContexte(t.contexteId)}</span><BadgeStatut statut={t.statut}/><span aria-hidden>→</span></div></Link>)}</div>}</section></>;
}
