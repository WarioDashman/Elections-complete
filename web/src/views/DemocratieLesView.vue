<script setup lang="ts">
import PageHeroComponent from '@/components/PageHeroComponent.vue'
</script>

<template>
    <PageHeroComponent
        title="Democratie &amp; het Nederlandse kiesstelsel"
        subtitle="Een korte geschiedenis van democratie en hoe verkiezingen in Nederland werken"
        icon="fas fa-landmark"
    />

    <div class="max-w-4xl mx-auto px-6 py-10 flex flex-col gap-10">

        <section class="flex flex-col gap-4">
            <h2 class="text-2xl font-bold text-(--primary-text) m-0 flex items-center gap-3">
                <i class="fas fa-earth-europe text-(--accent)" />
                Wat is democratie?
            </h2>
            <p class="text-(--color-text) leading-relaxed m-0">
                Het woord <strong>democratie</strong> komt uit het Grieks: <em>demos</em> (volk) en <em>kratos</em> (macht).
                Democratie betekent letterlijk: volksheerschappij. De burgers hebben zeggenschap over hoe het land bestuurd wordt,
                hetzij direct (directe democratie) hetzij via gekozen vertegenwoordigers (vertegenwoordigende democratie).
            </p>
            <p class="text-(--color-text) leading-relaxed m-0">
                Het idee ontstond in het oude Athene, omstreeks de 5e eeuw voor Christus. Burgers vergaderden op het marktplein
                en stemden rechtstreeks over wetten en oorlogen. Vrouwen, slaven en vreemdelingen waren echter uitgesloten — het was
                een democratie voor een kleine groep. Pas eeuwen later zouden de idealen van gelijkheid en universeel stemrecht
                werkelijkheid worden.
            </p>
        </section>

        <section class="flex flex-col gap-4">
            <h2 class="text-2xl font-bold text-(--primary-text) m-0 flex items-center gap-3">
                <i class="fas fa-scroll text-(--accent)" />
                Een korte geschiedenis
            </h2>
            <div class="flex flex-col gap-0 border-l-2 border-(--accent)/40 pl-6">

                <div class="relative flex flex-col gap-1 pb-7">
                    <span class="absolute -left-[2.05rem] top-1 w-4 h-4 rounded-full bg-(--accent) border-2 border-(--surface-card) shadow" />
                    <span class="text-sm font-bold text-(--accent)">508 v.Chr. — Athene</span>
                    <p class="text-(--color-text) leading-relaxed m-0">
                        Kleisthenes voert hervormingen door die Athene de eerste democratie ter wereld maken. Burgers krijgen directe
                        inspraak via de volksvergadering (<em>ekklesia</em>).
                    </p>
                </div>

                <div class="relative flex flex-col gap-1 pb-7">
                    <span class="absolute -left-[2.05rem] top-1 w-4 h-4 rounded-full bg-(--accent) border-2 border-(--surface-card) shadow" />
                    <span class="text-sm font-bold text-(--accent)">1215 — Magna Carta, Engeland</span>
                    <p class="text-(--color-text) leading-relaxed m-0">
                        Engelse baronnen dwingen koning Jan zonder Land de Magna Carta te ondertekenen. Dit document beperkt voor het
                        eerst de macht van de vorst en legt de basis voor rechtsstatelijkheid.
                    </p>
                </div>

                <div class="relative flex flex-col gap-1 pb-7">
                    <span class="absolute -left-[2.05rem] top-1 w-4 h-4 rounded-full bg-(--accent) border-2 border-(--surface-card) shadow" />
                    <span class="text-sm font-bold text-(--accent)">1581 — Republiek der Zeven Verenigde Nederlanden</span>
                    <p class="text-(--color-text) leading-relaxed m-0">
                        De Nederlanden zeggen de Spaanse koning af met het Plakkaat van Verlatinghe — een vroeg voorbeeld van volkssoevereiniteit
                        en een mijlpaal in de democratische geschiedenis van Nederland.
                    </p>
                </div>

                <div class="relative flex flex-col gap-1 pb-7">
                    <span class="absolute -left-[2.05rem] top-1 w-4 h-4 rounded-full .bg-(--accent) border-2 border-(--surface-card) shadow" />
                    <span class="text-sm font-bold text-(--accent)">1776 &amp; 1789 — Amerika &amp; Frankrijk</span>
                    <p class="text-(--color-text) leading-relaxed m-0">
                        De Amerikaanse Onafhankelijkheidsverklaring en de Franse Revolutie verspreiden de ideeën van vrijheid, gelijkheid
                        en broederschap over de wereld. De moderne representatieve democratie krijgt vorm.
                    </p>
                </div>

                <div class="relative flex flex-col gap-1 pb-7">
                    <span class="absolute -left-[2.05rem] top-1 w-4 h-4 rounded-full bg-(--accent) border-2 border-(--surface-card) shadow" />
                    <span class="text-sm font-bold text-(--accent)">1848 — Nederlandse Grondwet</span>
                    <p class="text-(--color-text) leading-relaxed m-0">
                        Thorbecke hervormt de Nederlandse grondwet. De ministers worden voortaan verantwoordelijk aan het parlement,
                        niet aan de koning. Dit is het begin van de parlementaire democratie in Nederland.
                    </p>
                </div>

                <div class="relative flex flex-col gap-1 pb-7">
                    <span class="absolute -left-[2.05rem] top-1 w-4 h-4 rounded-full bg-(--accent) border-2 border-(--surface-card) shadow" />
                    <span class="text-sm font-bold text-(--accent)">1917 — Algemeen mannenkiesrecht &amp; evenredige vertegenwoordiging</span>
                    <p class="text-(--color-text) leading-relaxed m-0">
                        Na de Pacificatie van 1917 krijgen alle Nederlandse mannen het recht om te stemmen. Tegelijkertijd wordt het
                        stelsel van evenredige vertegenwoordiging ingevoerd — het systeem dat Nederland tot op de dag van vandaag gebruikt.
                    </p>
                </div>

                <div class="relative flex flex-col gap-1">
                    <span class="absolute -left-[2.05rem] top-1 w-4 h-4 rounded-full bg-(--accent) border-2 border-(--surface-card) shadow" />
                    <span class="text-sm font-bold text-(--accent)">1919 — Vrouwenkiesrecht</span>
                    <p class="text-(--color-text) leading-relaxed m-0">
                        Nederlandse vrouwen krijgen actief kiesrecht. Winifred Weddington-Mees wordt een van de eerste vrouwen in de Tweede Kamer.
                    </p>
                </div>
            </div>
        </section>

        <section class="flex flex-col gap-4">
            <h2 class="text-2xl font-bold text-(--primary-text) m-0 flex items-center gap-3">
                <i class="fas fa-check-to-slot text-(--accent)" />
                Het Nederlandse kiesstelsel
            </h2>
            <p class="text-(--color-text) leading-relaxed m-0">
                Nederland heeft een <strong>zuiver evenredig kiesstelsel</strong>. Dat betekent dat het percentage stemmen dat een
                partij haalt, vrijwel direct overeenkomt met het percentage zetels dat zij in de Tweede Kamer krijgt. Er is geen
                kiesdrempel van betekenis: de enige drempel is de <em>kiesdeler</em> — het aantal stemmen dat nodig is voor één zetel.
            </p>

            <div class="grid grid-cols-1 sm:grid-cols-3 gap-4 mt-2">
                <div class="bg-(--surface-card) rounded-xl border border-(--color-border) p-5 flex flex-col gap-2">
                    <div class="w-10 h-10 rounded-full bg-(--primary-tint) flex items-center justify-center">
                        <i class="fas fa-pen text-(--primary-text)" />
                    </div>
                    <h3 class="font-bold text-(--color-heading) m-0">1. Stemmen</h3>
                    <p class="text-sm text-(--color-text-muted) leading-relaxed m-0">
                        Iedere Nederlander van 18 jaar of ouder mag stemmen. Je brengt een stem uit op een kandidaat van een partij naar keuze.
                    </p>
                </div>
                <div class="bg-(--surface-card) rounded-xl border border-(--color-border) p-5 flex flex-col gap-2">
                    <div class="w-10 h-10 rounded-full bg-(--primary-tint) flex items-center justify-center">
                        <i class="fas fa-calculator text-(--primary-text)" />
                    </div>
                    <h3 class="font-bold text-(--color-heading) m-0">2. Zetelverdeling</h3>
                    <p class="text-sm text-(--color-text-muted) leading-relaxed m-0">
                        De 150 zetels in de Tweede Kamer worden verdeeld via de methode-D'Hondt: het totale aantal stemmen wordt gedeeld
                        door het aantal te verdelen zetels. Het resultaat is de kiesdeler.
                    </p>
                </div>
                <div class="bg-(--surface-card) rounded-xl border border-(--color-border) p-5 flex flex-col gap-2">
                    <div class="w-10 h-10 rounded-full bg-(--primary-tint) flex items-center justify-center">
                        <i class="fas fa-users text-(--primary-text)" />
                    </div>
                    <h3 class="font-bold text-(--color-heading) m-0">3. Coalitievorming</h3>
                    <p class="text-sm text-(--color-text-muted) leading-relaxed m-0">
                        Geen enkele partij haalt ooit een absolute meerderheid (76 zetels). Partijen onderhandelen om een coalitie te
                        vormen en presenteren een regeerakkoord.
                    </p>
                </div>
            </div>
        </section>

        <section class="flex flex-col gap-4">
            <h2 class="text-2xl font-bold text-(--primary-text) m-0 flex items-center gap-3">
                <i class="fas fa-building-columns text-(--accent)" />
                De Tweede Kamer
            </h2>
            <p class="text-(--color-text) leading-relaxed m-0">
                De <strong>Tweede Kamer</strong> is het belangrijkste gekozen orgaan in Nederland. De 150 volksvertegenwoordigers
                debatteren over wetten, controleren de regering en kunnen moties indienen. De Tweede Kamer vergadert in Den Haag,
                in het gebouw van het Binnenhof.
            </p>
            <p class="text-(--color-text) leading-relaxed m-0">
                Naast de Tweede Kamer is er de <strong>Eerste Kamer</strong> (Senaat), die wetten toetst maar niet zelf initieert.
                De Eerste Kamer wordt niet rechtstreeks gekozen maar door de Provinciale Staten.
            </p>
            <div class="bg-(--primary-tint) border border-(--primary-text)/15 rounded-xl p-5 flex gap-4 items-start">
                <i class="fas fa-lightbulb text-(--accent) text-xl shrink-0 mt-0.5" />
                <p class="text-sm text-(--color-text) leading-relaxed m-0">
                    <strong>Wist je dat?</strong> Nederland telt momenteel 26 partijen die aan de Tweede Kamerverkiezingen van 2023
                    hebben deelgenomen. Daarvan haalden 25 partijen genoeg stemmen om vertegenwoordigd te zijn in de Kamer —
                    een teken van de brede politieke verscheidenheid in het Nederlandse stelsel.
                </p>
            </div>
        </section>

        <section class="flex flex-col gap-4">
            <h2 class="text-2xl font-bold text-(--primary-text) m-0 flex items-center gap-3">
                <i class="fas fa-scale-balanced text-(--accent)" />
                Voordelen en nadelen van evenredige vertegenwoordiging
            </h2>
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div class="bg-(--surface-card) border border-green-600/40 rounded-xl p-5 flex flex-col gap-3">
                    <h3 class="font-bold text-(--color-success-text) m-0 flex items-center gap-2">
                        <i class="fas fa-circle-check text-(--color-success-text)" /> Voordelen
                    </h3>
                    <ul class="flex flex-col gap-2 m-0 pl-0 list-none">
                        <li class="text-sm text-(--color-success-text) flex gap-2"><i class="fas fa-check mt-0.5 shrink-0" /><span>Elke stem telt even zwaar — weinig verspilde stemmen</span></li>
                        <li class="text-sm text-(--color-success-text) flex gap-2"><i class="fas fa-check mt-0.5 shrink-0" /><span>Kleine partijen en minderheden krijgen ook een stem</span></li>
                        <li class="text-sm text-(--color-success-text) flex gap-2"><i class="fas fa-check mt-0.5 shrink-0" /><span>Grote politieke verscheidenheid — de Kamer spiegelt de samenleving</span></li>
                    </ul>
                </div>
                <div class="bg-(--surface-card) border border-red-600/40 rounded-xl p-5 flex flex-col gap-3">
                    <h3 class="font-bold text-(--color-danger-text) m-0 flex items-center gap-2">
                        <i class="fas fa-circle-xmark text-(--color-danger-text)" /> Nadelen
                    </h3>
                    <ul class="flex flex-col gap-3 m-0 pl-0 list-none">
                        <li class="text-sm text-(--color-danger-text) flex gap-2"><i class="fas fa-xmark mt-0.5 shrink-0" /><span>Coalitievorming duurt vaak lang en leidt tot compromissen</span></li>
                        <li class="text-sm text-(--color-danger-text) flex gap-2"><i class="fas fa-xmark mt-0.5 shrink-0" /><span>Veel partijen maakt de politiek onoverzichtelijk</span></li>
                        <li class="text-sm text-(--color-danger-text) flex gap-2"><i class="fas fa-xmark mt-0.5 shrink-0" /><span>Geen directe band tussen kiezer en gekozene (geen kieskringen)</span></li>
                    </ul>
                </div>
            </div>
        </section>

        <section class="flex flex-col gap-4">
            <h2 class="text-2xl font-bold text-(--primary-text) m-0 flex items-center gap-3">
                <i class="fas fa-circle-info text-(--accent)" />
                Belangrijke verkiezingsbegrippen
            </h2>

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">

                <div class="bg-(--surface-card) rounded-xl border border-(--color-border) p-5">
                    <h3 class="font-bold text-(--color-heading) mb-2">
                        Politieke partij
                    </h3>
                    <p class="text-sm text-(--color-text-muted) leading-relaxed m-0">
                        Een politieke partij is een groep mensen met vergelijkbare ideeën over hoe
                        Nederland bestuurd moet worden. Partijen maken verkiezingsprogramma's en
                        stellen kandidaten voor verkiezingen beschikbaar.
                    </p>
                </div>

                <div class="bg-(--surface-card) rounded-xl border border-(--color-border) p-5">
                    <h3 class="font-bold text-(--color-heading) mb-2">
                        Kandidaat
                    </h3>
                    <p class="text-sm text-(--color-text-muted) leading-relaxed m-0">
                        Een kandidaat is iemand die namens een partij verkiesbaar is. Kiezers stemmen
                        uiteindelijk op een kandidaat van hun keuze.
                    </p>
                </div>

                <div class="bg-(--surface-card) rounded-xl border border-(--color-border) p-5">
                    <h3 class="font-bold text-(--color-heading) mb-2">
                        Stembureau
                    </h3>
                    <p class="text-sm text-(--color-text-muted) leading-relaxed m-0">
                        Een stembureau is de plaats waar mensen hun stem uitbrengen. Vaak zijn dit
                        scholen, buurthuizen of gemeentegebouwen. Medewerkers controleren de
                        stempas en zorgen dat de verkiezing eerlijk verloopt.
                    </p>
                </div>

                <div class="bg-(--surface-card) rounded-xl border border-(--color-border) p-5">
                    <h3 class="font-bold text-(--color-heading) mb-2">
                        Kiesdistrict (kieskring)
                    </h3>
                    <p class="text-sm text-(--color-text-muted) leading-relaxed m-0">
                        In veel landen is het land verdeeld in kiesdistricten of kieskringen.
                        Kiezers stemmen dan op vertegenwoordigers uit hun eigen regio. Nederland
                        kent voor de zetelverdeling echter één landelijke verkiezing, waardoor
                        iedere stem even zwaar meetelt.
                    </p>
                </div>

                <div class="bg-(--surface-card) rounded-xl border border-(--color-border) p-5">
                    <h3 class="font-bold text-(--color-heading) mb-2">
                        Kiesrecht
                    </h3>
                    <p class="text-sm text-(--color-text-muted) leading-relaxed m-0">
                        Kiesrecht betekent het recht om te stemmen of verkozen te worden.
                        Nederlanders van 18 jaar en ouder hebben actief kiesrecht voor de
                        Tweede Kamerverkiezingen.
                    </p>
                </div>

                <div class="bg-(--surface-card) rounded-xl border border-(--color-border) p-5">
                    <h3 class="font-bold text-(--color-heading) mb-2">
                        Coalitie
                    </h3>
                    <p class="text-sm text-(--color-text-muted) leading-relaxed m-0">
                        Een coalitie is een samenwerking van meerdere partijen die samen een
                        meerderheid vormen in het parlement en een regering vormen.
                    </p>
                </div>

            </div>
        </section>

        <section class="flex flex-col gap-3">
            <h2 class="text-2xl font-bold text-(--primary-text) m-0 flex items-center gap-3">
                <i class="fas fa-book-open text-(--accent)" />
                Verder lezen
            </h2>
            <div class="flex flex-col gap-2">
                <a href="https://www.rijksoverheid.nl/onderwerpen/verkiezingen" target="_blank" rel="noopener noreferrer"
                   class="flex items-center gap-3 text-sm text-(--primary-text) hover:text-(--accent) transition-colors no-underline">
                    <i class="fas fa-arrow-up-right-from-square text-xs" />
                    Rijksoverheid — Verkiezingen
                </a>
                <a href="https://www.kiesraad.nl" target="_blank" rel="noopener noreferrer"
                   class="flex items-center gap-3 text-sm text-(--primary-text) hover:text-(--accent) transition-colors no-underline">
                    <i class="fas fa-arrow-up-right-from-square text-xs" />
                    Kiesraad — officiële verkiezingsresultaten
                </a>
                <a href="https://nl.wikipedia.org/wiki/Evenredige_vertegenwoordiging" target="_blank" rel="noopener noreferrer"
                   class="flex items-center gap-3 text-sm text-(--primary-text) hover:text-(--accent) transition-colors no-underline">
                    <i class="fas fa-arrow-up-right-from-square text-xs" />
                    Wikipedia — Evenredige vertegenwoordiging
                </a>
                <a href="https://nl.wikipedia.org/wiki/Democratie" target="_blank" rel="noopener noreferrer"
                   class="flex items-center gap-3 text-sm text-(--primary-text) hover:text-(--accent) transition-colors no-underline">
                    <i class="fas fa-arrow-up-right-from-square text-xs" />
                    Wikipedia — Democratie
                </a>
            </div>
        </section>

    </div>
</template>
