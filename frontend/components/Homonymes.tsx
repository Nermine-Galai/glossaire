"use client";
import {useSearchParams} from "next/navigation";
import {useState} from "react";
import Link from "next/link";
import {listerContextes,trouverHomonymes} from "@/lib/api";
import {BadgeStatut,Chargement,Entete,MessageErreur,useDonnees} from "@/components/UI";
export default function Homonymes() {
 const params=useSearchParams(); const nom=params.get("nom")||"Cargo";
 return <Comparaison key={nom} nom={nom}/>;
}
function Comparaison({nom}:{nom:string}) {
 const [saisie,setSaisie]=useState(nom); const [recherche,setRecherche]=useState(nom);

 const vues=useDonnees(()=>trouverHomonymes(recherche),[recherche]); const contextes=useDonnees(listerContextes);
 return <><Entete surTitre="Langage omniprésent" titre="Homonymes" texte="Comparez le sens d’un même mot selon son contexte."/>
 <form className="panel search" onSubmit={e=>{e.preventDefault();setRecherche(saisie.trim());}}><label>Nom du terme<input value={saisie} onChange={e=>setSaisie(e.target.value)} required/></label><button>Comparer</button></form>
 <MessageErreur erreur={vues.erreur||contextes.erreur}/>{!vues.data&&!vues.erreur?<Chargement/>:vues.data?.length===0?<p className="muted">Aucun terme actif pour ce nom.</p>:<>
 <h2 className="section-title">« {recherche} » · {vues.data?.length} contexte(s)</h2>
 <div className="cards">{vues.data?.map(t=><article className="panel card" key={t.id}><div className="eyebrow">{contextes.data?.find(c=>c.id===t.contexteId)?.nom||t.contexteId}</div>
 <h2>{t.nom}</h2><BadgeStatut statut={t.statut}/><p>{t.definition}</p><h3>Exemples</h3><ul>{t.exemples.map((x,i)=><li key={i}>{x}</li>)}</ul>
 <Link className="text-link" href={"/termes/"+t.id}>Voir le terme →</Link></article>)}</div></>}</>;
}
