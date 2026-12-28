import type { Metadata } from "next";
import { Suspense } from "react";
import "./globals.css";
import Navigation from "@/components/Navigation";
export const metadata:Metadata={title:"Glossaire · Langage omniprésent",description:"Vocabulaire partagé par contexte métier"};
export default function Layout({children}:{children:React.ReactNode}) {
  return <html lang="fr"><body><Suspense fallback={<header className="top"/>}><Navigation/></Suspense><main className="container">{children}</main><footer>Glossaire · Langage omniprésent</footer></body></html>;
}
