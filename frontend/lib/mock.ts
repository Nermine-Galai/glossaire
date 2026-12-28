import type { Terme, Contexte, Evenement, Proposition, Modification, Filtres, Erreur } from "@/types/glossaire";

const contextes: Contexte[] = [
  {id:"booking", nom:"Booking", description:"Réservation des expéditions", typeSousDomaine:"SUPPORTING"},
  {id:"delivery", nom:"Delivery", description:"Acheminement du cargo", typeSousDomaine:"CORE"},
  {id:"customer", nom:"Customer", description:"Suivi des expéditions par le client", typeSousDomaine:"CORE"},
  {id:"billing", nom:"Billing", description:"Facturation", typeSousDomaine:"GENERIC"}
];
type Etat = { termes: Terme[]; evenements: Evenement[] };
const cle = "glossaire-mock-v1";
const messages: Record<string,string> = {
  NOM_INVALIDE:"Le nom doit contenir de 2 à 50 lettres, espaces, tirets ou apostrophes.",
  DEFINITION_INVALIDE:"La définition doit contenir de 10 à 500 caractères.",
  TERME_DEJA_EXISTANT:"Ce terme existe déjà dans ce contexte.",
  TRANSITION_INTERDITE:"Ce terme ne peut pas être validé dans son état actuel.",
  EXEMPLE_REQUIS:"Ajoutez au moins un exemple avant de valider ce terme.",
  TERME_OBSOLETE:"Un terme obsolète ne peut plus être modifié.",
  SUPPRESSION_INTERDITE:"Seul un terme proposé peut être supprimé.",
  TERME_INTROUVABLE:"Ce terme est introuvable.",
  CONTEXTE_INTROUVABLE:"Ce contexte est introuvable."
};
function erreur(code: string): never { throw {code, message:messages[code] || "Une erreur est survenue."} satisfies Erreur; }
function id() { return globalThis.crypto.randomUUID(); }
function maintenant() { return new Date().toISOString(); }
function initial(): Etat {
  const lignes: [string,string,string][] = [
    ["Cargo","delivery","Expédition à acheminer de son origine à sa destination."],
    ["Cargo","customer","Objet suivi par le client pendant son transport."],
    ["Cargo","billing","Objet facturable associé à une expédition."],
    ["Réservation","booking","Demande de transport enregistrée pour un client."],
    ["Itinéraire","delivery","Parcours prévu pour acheminer une expédition."],
    ["Client","customer","Personne ou organisation qui suit une expédition."],
    ["Facture","billing","Document qui détaille les montants à payer."],
    ["Tarif","billing","Prix appliqué à une prestation de transport."],
    ["Départ","delivery","Instant où le cargo quitte son origine."],
    ["Confirmation","booking","Accord confirmant une réservation."]
  ];
  const termes = lignes.map(([nom,contexteId,definition],i): Terme => ({
    id:id(), nom, contexteId, definition, exemples:[nom+" est utilisé dans ce contexte."],
    synonymes:[], statut:i < 3 ? "VALIDE" : "PROPOSE",
    dateCreation:"2027-01-10T09:30:00", dateModification:"2027-01-10T09:30:00"
  }));
  return {termes, evenements:termes.map(t=>({id:id(),type:t.statut==="VALIDE"?"TermeValide":"TermePropose",termeId:t.id,date:t.dateCreation}))};
}
let mem: Etat | undefined;
function lire(): Etat {
  if (typeof window !== "undefined") {
    const raw = window.localStorage.getItem(cle);
    if (raw) { try { return JSON.parse(raw) as Etat; } catch { /* nouvelle session */ } }
    const e = initial(); sauver(e); return e;
  }
  return mem ??= initial();
}
function sauver(e: Etat) { mem=e; if(typeof window!=="undefined") window.localStorage.setItem(cle,JSON.stringify(e)); }
function trouver(e:Etat, identifiant:string) { return e.termes.find(t=>t.id===identifiant) ?? erreur("TERME_INTROUVABLE"); }
function verifierDefinition(s:string) { if(s.trim().length<10 || s.trim().length>500) erreur("DEFINITION_INVALIDE"); }
function evenement(e:Etat,t:Terme,type:string) { e.evenements.push({id:id(),type,termeId:t.id,date:maintenant()}); }
const normaliser = (s:string)=>s.trim().toLocaleLowerCase("fr");
export const mock = {
  listerContextes: async () => structuredClone(contextes),
  listerTermes: async (f:Filtres={}) => lire().termes.filter(t=>
    (!f.contexteId || t.contexteId===f.contexteId) && (!f.statut || t.statut===f.statut) &&
    (!f.q || normaliser(t.nom).includes(normaliser(f.q)))).map(t=>structuredClone(t)),
  trouverTerme: async (identifiant:string) => structuredClone(trouver(lire(),identifiant)),
  proposerTerme: async (p:Proposition) => {
    const e=lire();
    if(!/^[\p{L} '\-]{2,50}$/u.test(p.nom.trim())) erreur("NOM_INVALIDE");
    verifierDefinition(p.definition);
    if(!contextes.some(c=>c.id===p.contexteId)) erreur("CONTEXTE_INTROUVABLE");
    if(e.termes.some(t=>normaliser(t.nom)===normaliser(p.nom) && t.contexteId===p.contexteId)) erreur("TERME_DEJA_EXISTANT");
    const date=maintenant();
    const t:Terme={...p,nom:p.nom.trim(),definition:p.definition.trim(),id:id(),statut:"PROPOSE",dateCreation:date,dateModification:date};
    e.termes.push(t); evenement(e,t,"TermePropose"); sauver(e); return structuredClone(t);
  },
  modifierTerme: async (identifiant:string,p:Modification) => {
    const e=lire(),t=trouver(e,identifiant);
    if(t.statut==="OBSOLETE") erreur("TERME_OBSOLETE");
    verifierDefinition(p.definition);
    Object.assign(t,{definition:p.definition.trim(),exemples:p.exemples,synonymes:p.synonymes,dateModification:maintenant()});
    sauver(e); return structuredClone(t);
  },
  validerTerme: async (identifiant:string) => {
    const e=lire(),t=trouver(e,identifiant);
    if(t.statut==="OBSOLETE") erreur("TERME_OBSOLETE");
    if(t.statut!=="PROPOSE") erreur("TRANSITION_INTERDITE");
    if(!t.exemples.some(x=>x.trim())) erreur("EXEMPLE_REQUIS");
    t.statut="VALIDE"; t.dateModification=maintenant(); evenement(e,t,"TermeValide"); sauver(e); return structuredClone(t);
  },
  rendreObsolete: async (identifiant:string) => {
    const e=lire(),t=trouver(e,identifiant);
    if(t.statut==="OBSOLETE") erreur("TERME_OBSOLETE");
    t.statut="OBSOLETE"; t.dateModification=maintenant(); evenement(e,t,"TermeRenduObsolete"); sauver(e); return structuredClone(t);
  },
  supprimerTerme: async (identifiant:string) => {
    const e=lire(),t=trouver(e,identifiant);
    if(t.statut!=="PROPOSE") erreur("SUPPRESSION_INTERDITE");
    e.termes=e.termes.filter(x=>x.id!==identifiant); sauver(e);
  },
  trouverHomonymes: async (nom:string) => lire().termes.filter(t=>t.statut!=="OBSOLETE" && normaliser(t.nom)===normaliser(nom)).sort((a,b)=>a.contexteId.localeCompare(b.contexteId)).map(t=>structuredClone(t)),
  listerEvenements: async (termeId?:string) => lire().evenements.filter(e=>!termeId || e.termeId===termeId).sort((a,b)=>b.date.localeCompare(a.date)).map(e=>structuredClone(e))
};
