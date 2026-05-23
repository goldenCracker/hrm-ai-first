# Durable Asset QR Label Printing Solution Analysis

Data: 2026-05-22  
Task: `TASK-081`  
Stato: Completed analysis

## Modello consigliato

Modello consigliato: `5.3 Codex`  
Motivazione: task documentale tecnico-operativo con confronto materiali/stampa e impatto su decisione hardware futura; richiede rigore pratico ma non reasoning architetturale profondo.  
Rischi e trade-off: `5.3 Spark` e adeguato solo per sintesi veloce, ma rischia minor profondita su vincoli fisici/materiali; `5.4` e preferibile solo se si estende a capitolato enterprise multi-sito o valutazioni economiche/compliance avanzate.  
QA separato: si, review dedicata con `5.4` o Gemini AI per verificare coerenza, regressioni di scope e completezza della checklist di test fisici.

## Obiettivo

Definire una baseline vendor-neutral per etichette QR durevoli su dispositivi/asset aziendali, prima di scegliere stampante, materiale definitivo o integrazioni software di stampa.

## Scope

- requisiti minimi tecnici e fisici dell etichetta;
- confronto opzioni: A4 adesivo, thermal transfer, servizio esterno;
- materiali candidati e ribbon candidati;
- protocollo di test fisico obbligatorio con criteri di accettazione.

## Fuori scope

- modifiche backend/frontend/API;
- integrazione stampanti o servizi di spool;
- acquisto hardware;
- scelta definitiva del modello stampante.

## Stato attuale rilevante

Nel prodotto esiste gia il flusso label frontend per Device con QR/asset code e formato usato in MVP (`60 x 40 mm`). Questo task valuta la durabilita fisica della stampa, non il flusso applicativo.

## Requisiti minimi (baseline)

1. QR leggibile da smartphone (Android/iOS) in condizioni di luce standard ufficio.
2. Etichetta leggibile anche dopo manipolazione e sfregamento.
3. Adesione stabile su plastica e metallo.
4. Materiale sintetico preferito: polyester, polypropylene, vinyl o equivalente industriale.
5. Per thermal transfer: pairing materiale+ribbon (wax/resin o resin) validato con test reali.
6. Preferenza 300 dpi per formati piccoli/medi.
7. Formati da validare: `50x30 mm`, `58x40 mm`, `60x40 mm` (o equivalente industriale vicino, es. `58.4x42.3 mm`).

## Vincoli tecnici QR da rispettare

### Margine e modulo

- Il QR richiede quiet zone di 4 moduli per lato.
- DENSO raccomanda almeno 4 dot per modulo per stabilita di lettura.
- A 300 dpi, 4 dot/modulo corrispondono a circa 0.33 mm modulo; a 5 dot/modulo circa 0.42 mm.

Formula utile:

`module_mm = (25.4 / dpi) * dot_per_module`

### Implicazioni pratiche sui formati target

- `50x30 mm`: fattibile per payload corto (asset code + URL breve/ID) con layout pulito e contrasto alto; richiede controllo stretto del modulo e della quiet zone.
- `58x40 mm` e `60x40 mm`: piu robusti per scanner smartphone eterogenei e tolleranze stampa, soprattutto con una riga testo (`assetCode`) sotto il QR.

### Nota smartphone

La leggibilita mobile dipende anche da camera/app/dispositivo; non basta il solo pass del test con un unico telefono.

## Materiali e tecnologia: linee guida vendor-neutral

### 1) A4 adesivo (laser/inkjet compatibile)

Pro:

- costo ingresso basso (riuso stampanti ufficio);
- rollout rapido pilota;
- facile produzione batch piccoli.

Contro:

- durabilita variabile in base a foglio, toner/ink e ambiente;
- minor controllo rispetto a thermal transfer industriale su abrasione/chimici;
- rischio disallineamento layout se template/driver non governati.

Materiale consigliato per questa opzione:

- film polyester heavy-duty/weatherproof con adesivo permanente;
- evitare carta standard per asset a ciclo vita lungo.

Quando usarla:

- volumi bassi/medi;
- pilota rapido senza CAPEX iniziale;
- ambienti non estremi.

### 2) Thermal transfer dedicata

Pro:

- migliore prevedibilita su durata stampa in ambienti reali;
- ampia scelta sintetici + ribbon;
- migliore governance su formati roll e processi ripetitivi.

Contro:

- CAPEX iniziale maggiore;
- necessita setup iniziale (media, ribbon, calibrazione, template).

Linee guida ribbon:

- wax/resin: compromesso costo/durata per scenari moderati;
- resin: preferibile con requisiti elevati di abrasione/chimici/esterno.

Quando usarla:

- volumi medi/alti;
- asset critici e vita etichetta lunga;
- ambienti con usura frequente.

### 3) Servizio esterno di stampa etichette

Pro:

- qualita industriale senza gestione interna immediata di stampante/ribbon;
- utile per lotti iniziali o rollout multi-sede.

Contro:

- lead time e dipendenza fornitore;
- minore flessibilita per ristampe urgenti o modifiche frequenti;
- va gestito il processo dati e controllo versioni layout.

Quando usarla:

- bootstrap rapido con volumi pianificati;
- assenza temporanea di competenze/stazione stampa interna.

## Confronto sintetico opzioni

| Criterio | A4 adesivo resistente | Thermal transfer dedicata | Servizio esterno |
|---|---|---|---|
| Durabilita attesa | media (dipende molto dal materiale) | alta (se pairing corretto) | medio-alta/alta (dipende SLA fornitore) |
| Investimento iniziale | basso | medio-alto | basso interno |
| Costo unitario a regime | medio | basso-medio (su volumi) | medio-alto |
| Flessibilita ristampa immediata | alta | alta | bassa |
| Qualita costante su grandi volumi | media | alta | alta |
| Dipendenza vendor esterno | bassa | bassa | alta |

## Requisiti minimi procurement (senza scegliere modello)

Per una futura eventuale stampante primaria (se thermal transfer):

1. supporto reale `300 dpi`;
2. supporto materiali sintetici (polyester/polypropylene/vinyl equivalenti);
3. compatibilita ribbon almeno wax/resin e resin;
4. gestione formato etichetta almeno nell intorno `50x30` - `60x40`;
5. driver stabile su OS target aziendali;
6. disponibilita consumabili multi-vendor in area geografica del cliente.

## Protocollo di validazione fisica obbligatorio

### Preparazione campioni

- almeno 3 combinazioni materiale/stampa (es. A4 polyester, thermal transfer wax/resin, thermal transfer resin o servizio esterno equivalente);
- almeno 10 etichette per combinazione;
- test su 2 superfici: plastica e metallo.

### Test step (obbligatori)

1. stampa QR e applicazione su device reale;
2. scansione immediata (`T0`) con almeno 2 smartphone (Android + iOS);
3. test sfregamento a secco (20 cicli manuali uniformi);
4. nuova scansione (`T1`);
5. uso operativo reale per alcuni giorni (target minimo 5-7 giorni);
6. nuova scansione (`T2`);
7. verifica adesione bordi/angoli e tenuta complessiva su plastica/metallo.

### Criteri minimi PASS

- scansione: almeno `95%` successi su ogni fase (`T0`, `T1`, `T2`) per ogni combinazione candidata;
- adesione: nessun distacco critico (sollevamento bordo > 2 mm su un lato lungo);
- leggibilita visiva: QR e testo supporto ancora identificabili senza ristampa;
- nessuna degradazione tale da richiedere sostituzione prima della finestra target di utilizzo.

Se due opzioni passano, scegliere in base a TCO e processo operativo (volumi, urgenze, centralizzazione stampa).

## Decisione operativa proposta (non definitiva)

### Fase 1 - Pilot rapido (2-3 settimane)

- Eseguire test con A4 polyester resistente + una combinazione thermal transfer sintetico/ribbon resin o wax-resin.
- Misurare pass/fail con checklist sopra.

### Fase 2 - Decisione go/no-go

- Se A4 raggiunge stabilmente i criteri PASS nel contesto reale: puo restare opzione primaria low-CAPEX.
- Se A4 non raggiunge i criteri PASS o la varianza e alta: thermal transfer diventa opzione primaria raccomandata.
- Servizio esterno resta alternativa ponte o per lotti massivi pianificati.

## Eventuale utility locale / integrazione futura (solo direzione)

Solo dopo scelta fisica della tecnologia primaria:

- definire template versionati per ciascun formato materiale;
- introdurre utility locale di stampa con mapping stampante/profilo media;
- eventuale integrazione service-based futura, mantenendo backend invariato nella fase iniziale.

## Rischi principali

1. scegliere stampante prima del pairing materiale+ribbon (rischio lock-in su risultati scarsi);
2. validare solo in laboratorio senza prova su device in uso reale;
3. usare materiali carta o direct thermal per ciclo vita lungo asset;
4. sottostimare variabilita scansione smartphone.

## Fonti primarie consultate

- DENSO WAVE - quiet zone, modulo e relazione dpi/dot: https://www.qrcode.com/en/howto/code.html
- DENSO WAVE - modulo minimo pratico e raccomandazione >=4 dot/modulo: https://www.qrcode.com/en/howto/cell.html
- DENSO WAVE - versioni QR e modulo per lato: https://www.qrcode.com/en/about/version.html
- DENSO WAVE FAQ - variabilita lettura su smartphone/camera: https://www.qrcode.com/en/faq.html?lang=en
- Zebra - differenza direct thermal vs thermal transfer, materiali sintetici e durata: https://prod-www.zebra.com/us/en/resource-library/faq/what-are-thermal-labels.html
- Zebra - categorie ribbon wax/wax-resin/resin e scenari d uso: https://www.zebra.com/us/en/products/supplies/ribbons.html
- Zebra - esempio ribbon resin ad alta resistenza (chimici/abrasione/temperatura) e nota pre-test applicativo: https://www.zebra.com/us/en/products/spec-sheets/supplies/ribbons/5095.html
- 3M - esempio adesivo per bonding permanente su plastica/metallo anche low surface energy: https://www.3m.com/3M/en_US/p/dc/v000186294/
- Avery - esempio etichette film laser con resistenza acqua/abrasione/UV e adesione su plastic/metallo: https://www.avery.com/products/labels/25524
- Avery UltraDuty - esempio livello alto (BS5609, chimici/abrasione/UV, laser): https://www.avery.com/products/labels/60501
- Avery size guide - riferimento pratico formato `50x30 mm`: https://www.avery.co.uk/sites/avery.co.uk/files/2021-10/AVERY_size_guide_rectangle_labels_UK.pdf
- Smartlabels size matrix - disponibilita commerciale formati `60x40` e `60x30` in foglio: https://www.smartlabels.co.uk/wp-content/uploads/2023/03/all-sizes-v21.pdf
