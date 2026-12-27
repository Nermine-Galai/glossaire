"use client";
import Link from "next/link";
import {usePathname} from "next/navigation";
const liens=[["/","Termes"],["/homonymes","Homonymes"],["/evenements","Événements"],["/contextes","Contextes"]];
export default function Navigation() {
  const chemin=usePathname();
  return <header className="top"><div className="nav-inner"><Link href="/" className="brand"><span className="mark">G</span><span>Glossaire<small>Langage omniprésent</small></span></Link>
    <nav aria-label="Navigation principale">{liens.map(([href,nom])=><Link key={href} href={href} className={(href==="/"?chemin==="/"||chemin.startsWith("/termes"):chemin.startsWith(href))?"active":""}>{nom}</Link>)}</nav></div></header>;
}
