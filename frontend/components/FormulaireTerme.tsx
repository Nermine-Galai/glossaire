"use client";
import {useState} from "react";
import {useRouter} from "next/navigation";
import Link from "next/link";
import {listerContextes,modifierTerme,proposerTerme} from "@/lib/api";
import type {Terme} from "@/types/glossaire";
import {MessageErreur,useDonnees} from "@/components/UI";
function ListeChamps({titre,valeurs,changer}:{titre:string;valeurs:string[];changer:(v:string[])=>void}) {
 return <fieldset><legend>{titre}</legend>{valeurs.map((v,i)=><div className="line-input" key={i}><input aria-label={titre+" "+(i+1)} value={v} onChange={e=>changer(valeurs.map((x,j)=>i===j?e.target.value:x))}/><button className="secondary" type="button" onClick={()=>changer(valeurs.filter((_,j)=>i!==j))}>Retirer</button></div>)}
 <button type="button" className="secondary" onClick={()=>changer([...valeurs,""])}>Ajouter une ligne</button></fieldset>;
}
export default function FormulaireTerme({terme}:{terme?:Terme}) {
 const router=useRouter(); const contextes=useDonnees(listerContextes);
 const [nom,setNom]=useState(terme?.nom||""); const [definition,setDefinition]=useState(terme?.definition||"");
 const [contexteId,setContexte]=useState(terme?.contexteId||""); const [exemples,setExemples]=useState(terme?.exemples||[]);
 const [synonymes,setSynonymes]=useState(terme?.synonymes||[]); const [erreur,setErreur]=useState<unknown>(); const [occupe,setOccupe]=useState(false);
 async function envoyer(e:React.FormEvent) {
  e.preventDefault(); setErreur(undefined); setOccupe(true);
  const contenu={definition,exemples:exemples.map(x=>x.trim()).filter(Boolean),synonymes:synonymes.map(x=>x.trim()).filter(Boolean)};
  try {const t=terme?await modifierTerme(terme.id,contenu):await proposerTerme({...contenu,nom,contexteId}); router.push("/termes/"+t.id);}
  catch(err){setErreur(err);} finally{setOccupe(false);}
 }
 return <form className="panel form" onSubmit={envoyer}><MessageErreur erreur={erreur||contextes.erreur}/>
 <label>Nom<input value={nom} disabled={!!terme} onChange={e=>setNom(e.target.value)} required/></label>
 <label>Contexte<select value={contexteId} disabled={!!terme} onChange={e=>setContexte(e.target.value)} required><option value="">Choisir un contexte</option>{contextes.data?.map(c=><option key={c.id} value={c.id}>{c.nom}</option>)}</select></label>
 <label>Définition<textarea rows={4} value={definition} onChange={e=>setDefinition(e.target.value)} required/></label>
 <ListeChamps titre="Exemples" valeurs={exemples} changer={setExemples}/><ListeChamps titre="Synonymes" valeurs={synonymes} changer={setSynonymes}/>
 <div className="actions"><button disabled={occupe} type="submit">{terme?"Modifier":"Proposer un terme"}</button><Link className="button secondary" href={terme?"/termes/"+terme.id:"/"}>Annuler</Link></div></form>;
}
