export type StatutTerme = "PROPOSE" | "VALIDE" | "OBSOLETE";
export type TypeSousDomaine = "CORE" | "SUPPORTING" | "GENERIC";
export interface Terme {
  id: string; nom: string; definition: string;
  exemples: string[]; synonymes: string[];
  contexteId: string; statut: StatutTerme;
  dateCreation: string; dateModification: string;
}
export interface Contexte { id: string; nom: string; description?: string; typeSousDomaine?: TypeSousDomaine }
export interface Evenement { id: string; type: string; termeId: string; date: string }
export interface Erreur { code: string; message: string }
export type Proposition = Pick<Terme, "nom" | "definition" | "exemples" | "synonymes" | "contexteId">;
export type Modification = Pick<Terme, "definition" | "exemples" | "synonymes">;
export interface Filtres { contexteId?: string; statut?: StatutTerme | ""; q?: string }
