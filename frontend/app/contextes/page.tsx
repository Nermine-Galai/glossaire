"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { listerContextes, messageErreur, trierParType, TYPES_SOUS_DOMAINE, type Contexte } from "@/lib/contextes";
import s from "./contextes.module.css";

const classeBadge = { CORE: s.core, SUPPORTING: s.supporting, GENERIC: s.generic };

export default function PageContextes() {
  const [contextes, setContextes] = useState<Contexte[]>();
  const [erreur, setErreur] = useState<unknown>();

  useEffect(() => {
    let actif = true;
    listerContextes().then(
      (liste) => { if (actif) setContextes(trierParType(liste)); },
      (e) => { if (actif) setErreur(e); },
    );
    return () => { actif = false; };
  }, []);

  return (
    <div className={s.page}>
      <section className={s.heading}>
        <div>
          <div className={s.eyebrow}>Bounded Contexts</div>
          <h1 className={s.title}>Contextes</h1>
          <p className={s.muted}>Chaque contexte a son propre langage : un même mot peut y avoir un sens différent.</p>
        </div>
        <Link className={s.button} href="/contextes/nouveau">Créer un contexte</Link>
      </section>

      {erreur ? <p role="alert" className={s.error}>{messageErreur(erreur)}</p>
        : !contextes ? <p className={s.muted} role="status">Chargement…</p>
        : contextes.length === 0 ? <p className={s.muted}>Aucun contexte pour le moment. Créez le premier.</p>
        : (
          <ul className={s.cards}>
            {contextes.map((c) => {
              const type = TYPES_SOUS_DOMAINE.find((t) => t.valeur === c.typeSousDomaine);
              return (
                <li className={s.card} key={c.id}>
                  <span className={`${s.badge} ${classeBadge[c.typeSousDomaine] || s.generic}`} title={type ? `${type.nom} : ${type.role}` : undefined}>
                    {c.typeSousDomaine}
                  </span>
                  <h2 className={s.cardName}>{c.nom}</h2>
                  <span className={s.code}>{c.id}</span>
                  {c.description ? <p className={s.description}>{c.description}</p> : null}
                </li>
              );
            })}
          </ul>
        )}
    </div>
  );
}
