# Minim 2 DSA - Preguntes frequents (FAQs)
Adrià Lafuente

## Estat
- T2 (backend): FaqsService amb la ruta GET /faqs. Es una ruta dummy que retorna una llista fixa de FAQs (date, question, answer, sender) i ho mostra per consola. Funciona be i surt a Swagger.
- T1 (Android): he afegit un boto "Preguntes freqüents" al menu principal que obre FaqsActivity. Demana les FAQs al backend amb Retrofit i les mostra en una llista. Tot funciona bé.

## Errors / dubtes
- Cap.

## Pendent
- Les FAQs son fixes, no es guarden a la base de dades.
- No se si el boto havia d'anar al menu principal o al perfil, l'he posat al menu principal.

## Servei REST (/dsaApp/elgolpe)
- GET /faqs: llista de preguntes frequents. 200 ok.

## Evidencies
- Les captures estan al zip de l'entrega d'Atenea.