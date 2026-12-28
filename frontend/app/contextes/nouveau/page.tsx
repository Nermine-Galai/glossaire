"use client";

import { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { creerContexte, messageErreur, TYPES_SOUS_DOMAINE, type TypeSousDomaine } from "@/lib/contextes";
import s from "../contextes.module.css";

export default function PageNouveauContexte() {
  const router = useRouter();
  const [code, setCode] = useState("");
  const [nom, setNom] = useState("");
  const [description, setDescription] = useState("");
  const [type, setType] = useState<TypeSousDomaine | "">("");
  const [erreur, setErreur] = useState<unknown>();
  const [occupe, setOccupe] = useState(false);

  async function envoyer(e: React.FormEvent) {
    e.preventDefault();
    setErreur(undefined);
    setOccupe(true);
    try {
      await creerContexte({ id: code.trim(), nom, description, typeSousDomaine: type as TypeSousDomaine });
      router.push("/contextes");
    } catch (err) {
      setErreur(err);
      setOccupe(false);
    }
  }

  return (
    <div className={s.page}>
      <section className={s.heading}>
        <div>
          <div className={s.eyebrow}>Contextes</div>
          <h1 className={s.title}>Créer un contexte</h1>
          <p className={s.muted}>Un contexte délimite un langage : ses termes n’ont de sens qu’à l’intérieur.</p>
        </div>
      </section>

      <form className={s.form} onSubmit={envoyer}>
        {erreur ? <p role="alert" className={s.error}>{messageErreur(erreur)}</p> : null}

        <label className={s.field}>
          Code
          <input value={code} onChange={(e) => setCode(e.target.value)} placeholder="ex. delivery" autoComplete="off" spellCheck={false} required aria-describedby="aide-code" />
          <span className={s.hint} id="aide-code">2 à 30 lettres minuscules ou tirets. Il identifie le contexte et ne change plus ensuite.</span>
        </label>

        <label className={s.field}>
          Nom
          <input value={nom} onChange={(e) => setNom(e.target.value)} placeholder="ex. Delivery" maxLength={100} required />
        </label>

        <label className={s.field}>
          Description
          <textarea rows={3} value={description} onChange={(e) => setDescription(e.target.value)} maxLength={500} />
        </label>

        <label className={s.field}>
          Type de sous-domaine
          <select value={type} onChange={(e) => setType(e.target.value as TypeSousDomaine | "")} required>
            <option value="">Choisir un type</option>
            {TYPES_SOUS_DOMAINE.map((t) => <option key={t.valeur} value={t.valeur}>{t.nom} : {t.role}</option>)}
          </select>
        </label>

        <div className={s.actions}>
          <button className={s.button} type="submit" disabled={occupe}>Créer un contexte</button>
          <Link className={`${s.button} ${s.secondary}`} href="/contextes">Annuler</Link>
        </div>
      </form>
    </div>
  );
}
