"use client";
import { Suspense } from "react";
import {useParams,useRouter} from "next/navigation";
import {useState} from "react";
import Link from "next/link";
import * as api from "@/lib/api";
import {BadgeStatut,Chargement,Entete,MessageErreur,dateLisible,useDonnees} from "@/components/UI";
function Detail() {
 const {id}=useParams<{id:string}>(); const router=useRouter();
 const terme=useDonnees(()=>api.trouverTerme(id),[id]);
 const contextes=useDonnees(api.listerContextes);
 const t=terme.data;
 const homonymes=useDonnees(()=>t?api.trouverHomonymes(t.nom):Promise.resolve([]),[t?.nom]);
 const [erreur,setErreur]=useState<unknown>(); const [occupe,setOccupe]=useState(false);
 const autres=homonymes.data?.filter(x=>x.contexteId!==t?.contexteId)||[];
 const nomContexte=(c:string)=>contextes.data?.find(x=>x.id===c)?.nom||c;
 async function action(f:()=>Promise<unknown>, supprimer=false) {
  setErreur(undefined); setOccupe(true);
  try {await f(); if(supprimer) router.push("/"); else terme.recharger();}
  catch(e){setErreur(e);} finally{setOccupe(false);}
 }
 if(!t) return <><MessageErreur erreur={terme.erreur}/>{!terme.erreur&&<Chargement/>}</>;
 return <><Entete surTitre="Fiche du terme" titre={t.nom} texte={"Contexte · "+nomContexte(t.contexteId)}><BadgeStatut statut={t.statut}/></Entete>
 <section className="panel detail"><MessageErreur erreur={erreur||homonymes.erreur}/>
 <h2>Définition</h2><p>{t.definition}</p><h2>Exemples</h2>{t.exemples.length?<ul>{t.exemples.map((x,i)=><li key={i}>{x}</li>)}</ul>:<p className="muted">Aucun exemple.</p>}
 <h2>Synonymes</h2><p>{t.synonymes.join(", ")||"Aucun synonyme."}</p>
 {autres.length>0&&<aside className="notice">Ce mot existe aussi dans : {autres.map(x=>nomContexte(x.contexteId)).join(", ")}.</aside>}
 <Link className="text-link" href={"/homonymes?nom="+encodeURIComponent(t.nom)}>Voir les homonymes →</Link>
 <p className="muted">Modifié le {dateLisible(t.dateModification)}</p>
 <div className="actions">
 {t.statut!=="OBSOLETE"&&<><Link className="button secondary" href={"/termes/"+id+"/modifier"}>Modifier</Link>
 {t.statut==="PROPOSE"&&<button disabled={occupe||!t.exemples.some(x=>x.trim())} title={!t.exemples.length?"Ajoutez un exemple pour valider":undefined} onClick={()=>action(()=>api.validerTerme(id))}>Valider</button>}
 <button className="secondary" disabled={occupe} onClick={()=>action(()=>api.rendreObsolete(id))}>Rendre obsolète</button></>}
 {t.statut==="PROPOSE"&&<button className="danger" disabled={occupe} onClick={()=>{if(window.confirm("Supprimer ce terme proposé ?")) void action(()=>api.supprimerTerme(id),true);}}>Supprimer</button>}
 </div></section><Link className="text-link" href="/">← Tous les termes</Link></>;
}

export default function Page() { return <Suspense fallback={<Chargement/>}><Detail/></Suspense>; }