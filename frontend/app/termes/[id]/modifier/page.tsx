"use client";
import { Suspense } from "react";
import {useParams} from "next/navigation";
import {trouverTerme} from "@/lib/api";
import FormulaireTerme from "@/components/FormulaireTerme";
import {Chargement,Entete,MessageErreur,useDonnees} from "@/components/UI";
function Modifier() {
 const {id}=useParams<{id:string}>(); const {data:t,erreur}=useDonnees(()=>trouverTerme(id),[id]);
 return <><Entete surTitre="Termes" titre="Modifier un terme" texte="Mettez à jour la définition, les exemples et les synonymes."/>
 <MessageErreur erreur={erreur}/>{!t&&!erreur?<Chargement/>:t?.statut==="OBSOLETE"?<p>Un terme obsolète ne peut plus être modifié.</p>:t?<FormulaireTerme key={t.id} terme={t}/>:null}</>;
}

export default function Page() { return <Suspense fallback={<Chargement/>}><Modifier/></Suspense>; }