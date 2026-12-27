import {Suspense} from "react";
import Homonymes from "@/components/Homonymes";
export default function Page(){return <Suspense fallback={<p>Chargement…</p>}><Homonymes/></Suspense>;}
