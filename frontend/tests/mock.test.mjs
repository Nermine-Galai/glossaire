import test from "node:test";
import assert from "node:assert/strict";
import {readFile} from "node:fs/promises";
import ts from "typescript";
const source=await readFile(new URL("../lib/mock.ts",import.meta.url),"utf8");
const js=ts.transpileModule(source,{compilerOptions:{module:ts.ModuleKind.ESNext,target:ts.ScriptTarget.ES2022}}).outputText;
const {mock}=await import("data:text/javascript;base64,"+Buffer.from(js).toString("base64"));

test("homonymes et cycle de vie du terme",async()=>{
  assert.equal((await mock.trouverHomonymes("cargo")).length,3);
  assert.equal((await mock.listerContextes()).length,4);
  const p={nom:"Port",definition:"Lieu où les navires accostent.",contexteId:"delivery",exemples:[],synonymes:[]};
  await assert.rejects(mock.proposerTerme({...p,nom:"1"}),e=>e.code==="NOM_INVALIDE");
  await assert.rejects(mock.proposerTerme({...p,definition:"court"}),e=>e.code==="DEFINITION_INVALIDE");
  const t=await mock.proposerTerme(p);
  await assert.rejects(mock.proposerTerme({...p,nom:"port"}),e=>e.code==="TERME_DEJA_EXISTANT");
  await assert.rejects(mock.validerTerme(t.id),e=>e.code==="EXEMPLE_REQUIS");
  await mock.modifierTerme(t.id,{definition:p.definition,exemples:["Le navire arrive au port."],synonymes:[]});
  assert.equal((await mock.validerTerme(t.id)).statut,"VALIDE");
  await assert.rejects(mock.validerTerme(t.id),e=>e.code==="TRANSITION_INTERDITE");
  await assert.rejects(mock.supprimerTerme(t.id),e=>e.code==="SUPPRESSION_INTERDITE");
  assert.equal((await mock.rendreObsolete(t.id)).statut,"OBSOLETE");
  await assert.rejects(mock.modifierTerme(t.id,p),e=>e.code==="TERME_OBSOLETE");
  await assert.rejects(mock.rendreObsolete(t.id),e=>e.code==="TERME_OBSOLETE");
  assert.equal((await mock.trouverHomonymes("port")).length,0);
  assert.equal((await mock.listerEvenements(t.id)).length,3);
  const a=await mock.proposerTerme({...p,nom:"Quai"});
  await mock.supprimerTerme(a.id);
  await assert.rejects(mock.trouverTerme(a.id),e=>e.code==="TERME_INTROUVABLE");
});

test("filtres, contexte inconnu et obsolescence directe",async()=>{
  const p={nom:"Escale",definition:"Arrêt prévu pendant le transport.",contexteId:"delivery",exemples:["Une escale à Tunis."],synonymes:[]};
  await assert.rejects(mock.proposerTerme({...p,contexteId:"inconnu"}),e=>e.code==="CONTEXTE_INTROUVABLE");
  const t=await mock.proposerTerme(p);
  const autre=await mock.proposerTerme({...p,contexteId:"booking"});
  assert.equal((await mock.listerTermes({q:"escale",contexteId:"delivery",statut:"PROPOSE"})).length,1);
  assert.equal((await mock.trouverHomonymes("ESCALE")).length,2);
  await mock.rendreObsolete(t.id);
  assert.equal((await mock.trouverHomonymes("Escale")).length,1);
  assert.equal((await mock.listerTermes({q:"escale",statut:"OBSOLETE"}))[0].id,t.id);
  await assert.rejects(mock.supprimerTerme(t.id),e=>e.code==="SUPPRESSION_INTERDITE");
  await assert.rejects(mock.validerTerme(t.id),e=>e.code==="TERME_OBSOLETE");
  assert.deepEqual((await mock.listerEvenements(t.id)).map(e=>e.type).sort(),["TermePropose","TermeRenduObsolete"].sort());
  await mock.validerTerme(autre.id);
  const modifie=await mock.modifierTerme(autre.id,{definition:"Arrêt commercial pendant le transport.",exemples:p.exemples,synonymes:["Arrêt"]});
  assert.equal(modifie.statut,"VALIDE");
  assert.deepEqual(modifie.synonymes,["Arrêt"]);
});