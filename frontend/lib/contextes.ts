// Module Contexte : appels API + fausses données (membre C).
// Les pages n'appellent jamais fetch directement : elles passent par ce fichier.

export type TypeSousDomaine = "CORE" | "SUPPORTING" | "GENERIC";

// JSON « Contexte » du contrat (Partie 1, section 7.2)
export interface Contexte {
  id: string;
  nom: string;
  description?: string | null;
  typeSousDomaine: TypeSousDomaine;
}

export interface Erreur {
  code: string;
  message: string;
}

const USE_MOCK = process.env.NEXT_PUBLIC_USE_MOCK === "true";
const URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api";

export const TYPES_SOUS_DOMAINE: { valeur: TypeSousDomaine; nom: string; role: string }[] = [
  { valeur: "CORE", nom: "Core", role: "le cœur du métier" },
  { valeur: "SUPPORTING", nom: "Supporting", role: "aide le cœur du métier" },
  { valeur: "GENERIC", nom: "Generic", role: "besoin commun à beaucoup de logiciels" },
];

const MESSAGES: Record<string, string> = {
  CODE_CONTEXTE_INVALIDE: "Le code doit contenir 2 à 30 lettres minuscules ou tirets (ex. delivery).",
  CONTEXTE_DEJA_EXISTANT: "Un contexte avec ce code existe déjà.",
  CONTEXTE_INVALIDE: "Le nom doit contenir 2 à 100 caractères et le type de sous-domaine est obligatoire.",
  CONTEXTE_INTROUVABLE: "Ce contexte est introuvable.",
  RESEAU: "Impossible de joindre le serveur.",
};

function erreur(code: string): Erreur {
  return { code, message: MESSAGES[code] || "Une erreur est survenue." };
}

/** Traduit une erreur {code, message} en phrase claire pour l'interface. */
export function messageErreur(e: unknown): string {
  const { code, message } = (e || {}) as Partial<Erreur>;
  return (code && MESSAGES[code]) || message || "Une erreur est survenue.";
}

// Fausses données : les 4 contextes de l'exemple cargo du cours.
let mock: Contexte[] = [
  { id: "booking", nom: "Booking", description: "Réservation du cargo", typeSousDomaine: "SUPPORTING" },
  { id: "delivery", nom: "Delivery", description: "Acheminement du cargo", typeSousDomaine: "CORE" },
  { id: "customer", nom: "Customer Logistics", description: "Logistique client", typeSousDomaine: "SUPPORTING" },
  { id: "billing", nom: "Billing", description: "Facturation", typeSousDomaine: "GENERIC" },
];

async function requete<T>(chemin: string, init?: RequestInit): Promise<T> {
  let r: Response;
  try {
    r = await fetch(URL + chemin, { cache: "no-store", ...init });
  } catch {
    throw erreur("RESEAU");
  }
  if (!r.ok) {
    const e = (await r.json().catch(() => null)) as Partial<Erreur> | null;
    throw { code: e?.code || "HTTP", message: e?.message || "Une erreur est survenue." } satisfies Erreur;
  }
  return r.json() as Promise<T>;
}

export async function listerContextes(): Promise<Contexte[]> {
  if (USE_MOCK) return mock;
  return requete("/contextes");
}

export async function trouverContexte(id: string): Promise<Contexte> {
  if (USE_MOCK) {
    const c = mock.find((m) => m.id === id);
    if (!c) throw erreur("CONTEXTE_INTROUVABLE");
    return c;
  }
  return requete("/contextes/" + encodeURIComponent(id));
}

export async function creerContexte(c: Contexte): Promise<Contexte> {
  if (USE_MOCK) {
    // Mêmes règles que le backend : RC1, RC2, RC3.
    if (!/^[a-z-]{2,30}$/.test(c.id)) throw erreur("CODE_CONTEXTE_INVALIDE");
    if (mock.some((m) => m.id === c.id)) throw erreur("CONTEXTE_DEJA_EXISTANT");
    const nom = (c.nom || "").trim();
    const description = (c.description || "").trim();
    const typeConnu = TYPES_SOUS_DOMAINE.some((t) => t.valeur === c.typeSousDomaine);
    if (nom.length < 2 || nom.length > 100 || description.length > 500 || !typeConnu) throw erreur("CONTEXTE_INVALIDE");
    const cree: Contexte = { id: c.id, nom, description: description || null, typeSousDomaine: c.typeSousDomaine };
    mock = [...mock, cree];
    return cree;
  }
  return requete("/contextes", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(c),
  });
}

/** Les contextes CORE en premier, puis SUPPORTING, puis GENERIC ; par nom dans chaque groupe. */
export function trierParType(contextes: Contexte[]): Contexte[] {
  const rang = (c: Contexte) => TYPES_SOUS_DOMAINE.findIndex((t) => t.valeur === c.typeSousDomaine);
  return [...contextes].sort((a, b) => rang(a) - rang(b) || a.nom.localeCompare(b.nom, "fr"));
}
