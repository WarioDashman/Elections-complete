package com.sem3_5.elections.repository;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.Account.Role;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.model.Reply;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.util.ClassUtils.getUserClass;

/**
 * CommandLineRunner that seeds initial accounts, forums, and replies on startup.
 */
/**
 * Application startup component that loads Dutch election data into the database.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    @Autowired
    private EntityRepository<Account> accountsRepo;

    @Autowired
    private ForumRepository forumRepository;

    @Autowired
    private ElectionRepository electionRepository;

    @Autowired
    private ReplyRepository replyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Running CommandLine Startup");
        List<Account> accounts = createInitialAccounts();
        createInitialForumsAndReplies(accounts);

        log.info("Injected accounts from {}",
                (this.accountsRepo != null ? getUserClass(this.accountsRepo.getClass()).getName() : "none"));
    }

    private List<Account> createInitialAccounts() {
        List<Account> accounts = this.accountsRepo.findAll();
        if (!accounts.isEmpty()) return accounts;

        log.info("Configuring some initial accounts in the repository");
        String encodedPassword = passwordEncoder.encode("welcome");

        Account admin = new Account("admin@hva.nl", "Admin");
        admin.setHashedPassword(encodedPassword);
        admin.setRole(Role.ADMIN);
        accounts.add(this.accountsRepo.save(admin));

        Account aliAccount = new Account("k.irfaan.k@outlook.com", "AliB");
        aliAccount.setHashedPassword(encodedPassword);
        aliAccount.setRole(Role.ADMIN);
        accounts.add(this.accountsRepo.save(aliAccount));

        for (String[] userData : new String[][]{
                {"user1@hva.nl", "User1"},
                {"user2@hva.nl", "User2"},
                {"user3@hva.nl", "User3"}
        }) {
            Account account = new Account(userData[0], userData[1]);
            account.setHashedPassword(encodedPassword);
            accounts.add(this.accountsRepo.save(account));
        }

        for (Account a : accounts) {
            log.info("Added account: {} (initial password = 'welcome')", a);
        }

        return accounts;
    }

    private void createInitialForumsAndReplies(List<Account> accounts) {
        if (!forumRepository.findAll().isEmpty()) return;

        Account admin = accounts.get(0);
        Account user1 = accounts.size() > 1 ? accounts.get(1) : admin;
        Account user2 = accounts.size() > 2 ? accounts.get(2) : admin;
        Account user3 = accounts.size() > 3 ? accounts.get(3) : admin;

        Forum f1 = createForum(admin,
            "Wat vinden jullie van de uitslag van TK2023?",
            "De Tweede Kamerverkiezingen van november 2023 hebben een verrassende uitslag opgeleverd. De PVV van Geert Wilders werd veruit de grootste partij. Hadden jullie dit verwacht? En wat betekent dit voor de toekomst van Nederland?",
            "Uitslag", "TK2023", LocalDateTime.of(2023, 11, 23, 9, 15));

        Forum f2 = createForum(admin,
            "Is de PVV te extreem voor een stabiele coalitie?",
            "Nu de PVV de grootste is geworden, is de vraag of andere partijen bereid zijn om met Wilders samen te werken. VVD, NSC en BBB lijken open te staan, maar is een dergelijke coalitie wel werkbaar op de lange termijn? Wat zijn jullie gedachten?",
            "Coalitie", "TK2023", LocalDateTime.of(2023, 11, 24, 14, 30));

        createForum(admin,
            "De formatie duurt te lang — wie is verantwoordelijk?",
            "We zijn inmiddels maanden verder en er is nog steeds geen nieuw kabinet. De onderhandelingen lijken steeds opnieuw vast te lopen. Wie draagt hiervoor de verantwoordelijkheid? En hoe lang kan dit nog doorgaan voordat het schadelijk wordt voor Nederland?",
            "Formatie", "TK2023", LocalDateTime.of(2024, 1, 10, 11, 0));

        createForum(admin,
            "Waarom stemt de jeugd anders dan ouderen?",
            "Uit exitpolls bleek duidelijk dat jongeren massaal anders stemden dan de oudere generaties. Jongeren kozen vaker voor GroenLinks-PvdA of D66, terwijl ouderen meer op PVV of VVD stemden. Hoe verklaren jullie dit verschil? Heeft het te maken met sociale media, onderwijs of iets anders?",
            "Stemgedrag", "TK2023", LocalDateTime.of(2023, 11, 25, 16, 45));

        createForum(admin,
            "NSC als scharnierpunt in de formatie — wat vinden jullie?",
            "Nieuw Sociaal Contract van Pieter Omtzigt lijkt de sleutelrol te spelen in de formatie. Ze willen bestuurlijke vernieuwing en stellen harde eisen aan een coalitieakkoord. Is NSC terecht zo kritisch, of blokkeren ze onnodig de vorming van een nieuw kabinet?",
            "Formatie", "TK2023", LocalDateTime.of(2024, 1, 18, 10, 20));

        createForum(admin,
            "Heeft GroenLinks-PvdA een toekomst na TK2023?",
            "De samenwerking tussen GroenLinks en PvdA leverde de op één na grootste partij op, maar ze blijven in de oppositie. Was de fusie een slimme zet? En wat moeten ze nu doen om relevant te blijven? Kunnen ze de progressieve kiezers vasthouden?",
            "Partijen", "TK2023", LocalDateTime.of(2023, 12, 5, 13, 0));

        createForum(admin,
            "Regionale verschillen in stemgedrag — valt het jullie op?",
            "Wie de kaart van Nederland erbij pakt, ziet grote regionale verschillen. In de Randstad wordt heel anders gestemd dan in Zeeland of Limburg. Hoe komt dit? En zegt dit iets over de kloof tussen stad en platteland in ons land?",
            "Stemgedrag", "TK2023", LocalDateTime.of(2023, 11, 28, 9, 0));

        createForum(admin,
            "BBB in de coalitie: goed of slecht voor het platteland?",
            "BoerBurgerBeweging deed het goed bij de verkiezingen en lijkt deel uit te maken van de onderhandelingen. Aan de ene kant goed voor de agrarische sector, maar heeft BBB ook een duidelijk programma op andere beleidsterreinen? Wat verwachten jullie van hun rol?",
            "Coalitie", "TK2023", LocalDateTime.of(2023, 12, 12, 15, 30));

        createForum(admin,
            "Waarom waren de peilingen zo ver naast de werkelijkheid?",
            "Vrijwel alle peilingen voorspelden een veel kleiner verschil tussen de partijen. De PVV schoot er uiteindelijk ver bovenuit. Hoe kan het dat peilingbureaus er zo naast zaten? Speelt het \"stemhokjegeheim\" een rol, of is er iets anders aan de hand?",
            "Uitslag", "TK2023", LocalDateTime.of(2023, 11, 26, 18, 0));

        createForum(admin,
            "Wat moet de VVD doen om te overleven?",
            "De VVD verloor fors bij TK2023. Dilan Yeşilgöz werd fractievoorzitter maar staat nu voor een enorme uitdaging. Moet de VVD meer naar het midden bewegen, of juist scherper worden aan de rechterkant? En is deelname aan een kabinet-Wilders slim of zelfdestructief?",
            "Partijen", "TK2023", LocalDateTime.of(2024, 1, 2, 12, 0));

        createForum(user1,
            "Hoe kijken jullie terug op het debat voor de verkiezingen?",
            "De televisiederatten waren dit jaar drukker bezocht dan ooit. Wilders deed het opvallend goed voor de camera. Heeft het debat jullie stemkeuze beïnvloed? En welke kandidaat vond jij het sterkst overkomen?",
            "Uitslag", "TK2023", LocalDateTime.of(2023, 11, 20, 19, 0));

        createForum(user1,
            "Gaat het nieuwe kabinet de stikstofcrisis oplossen?",
            "BBB is mede groot geworden door de boerenprotesten. Nu ze in de coalitie zitten, wordt verwacht dat ze het stikstofbeleid omgooien. Maar is dat realistisch? De Europese regels liggen er toch echt. Hoe kijken jullie aan tegen de stikstofaanpak van het nieuwe kabinet?",
            "Coalitie", "TK2023", LocalDateTime.of(2024, 2, 14, 10, 0));

        createForum(user1,
            "Welke rol speelt sociale media bij de winst van de PVV?",
            "De PVV was nauwelijks aanwezig in traditionele media maar domineerde op X (Twitter) en TikTok. Jongeren kregen via algoritmes steeds vaker PVV-content voorgeschoteld. Is sociale media de nieuwe campagnestrategie? En moeten platforms hier verantwoordelijkheid voor nemen?",
            "Stemgedrag", "TK2023", LocalDateTime.of(2023, 12, 1, 14, 0));

        createForum(user2,
            "Moeten er hogere drempels komen voor kleine partijen?",
            "Bij TK2023 kwamen er opnieuw veel kleine partijen in de Kamer. Critici zeggen dat dit de coalitievorming bemoeilijkt. Maar anderen wijzen op het belang van representatie. Wat vinden jullie: moet er een kiesdrempel komen in Nederland?",
            "Formatie", "TK2023", LocalDateTime.of(2024, 1, 22, 9, 30));

        createForum(user2,
            "Is D66 nog relevant na de verkiezingsuitslag?",
            "D66 verloor zwaar bij TK2023. Rob Jetten bleef leider, maar de partij staat voor een identiteitscrisis. Zijn ze te veel meegegaan met Rutte? Of is de progressief-liberale ruimte simpelweg gekrompen? Wat moet D66 doen om het vertrouwen terug te winnen?",
            "Partijen", "TK2023", LocalDateTime.of(2024, 1, 8, 11, 0));

        createForum(user2,
            "Wat betekent Wilders premier worden voor het buitenlandbeleid?",
            "De PVV heeft historisch kritische standpunten over de EU, NAVO en buitenlandse hulp. Nu Wilders formatiegesprekken leidt, vragen andere landen zich af wat dit betekent. Hoe denken jullie dat Nederland internationaal zal veranderen onder een kabinet-Wilders?",
            "Coalitie", "TK2023", LocalDateTime.of(2024, 2, 5, 16, 0));

        createForum(user3,
            "Heeft Nederland een nieuw kiesstelsel nodig?",
            "Het huidige stelsel van evenredige vertegenwoordiging levert stabiliteitsproblemen op. Sommigen pleiten voor districtenstelsels zoals in Duitsland of het VK. Maar dan verdwijnt de pluriformiteit van de Tweede Kamer. Wat vinden jullie: aanpassen of behouden?",
            "Formatie", "TK2023", LocalDateTime.of(2024, 3, 3, 10, 0));

        createForum(user3,
            "Stemde jij voor het eerst bij TK2023? Hoe was dat?",
            "Een groeiend deel van de kiezers stemde dit jaar voor het allereerst. Wat dreef je naar de stembus? En hoe heb je je keuze gemaakt? Delen van persoonlijke ervaringen is welkom — wat heeft je uiteindelijk overtuigd?",
            "Stemgedrag", "TK2023", LocalDateTime.of(2023, 11, 27, 20, 0));

        createForum(user3,
            "Moet de vergoeding voor Kamerleden omhoog?",
            "Er is een discussie gaande over de arbeidsvoorwaarden van volksvertegenwoordigers. Sommigen zeggen dat een hogere vergoeding zorgt voor betere kandidaten. Anderen vinden het ongepast gezien de bezuinigingen. Wat is jouw mening?",
            "Overig", "TK2023", LocalDateTime.of(2024, 3, 18, 13, 0));

        createForum(admin,
            "Hoe transparant is het formatieproces eigenlijk?",
            "De formateur overlegt achter gesloten deuren. Burgers weten nauwelijks wat er besproken wordt totdat er een akkoord ligt. Zou het formatieproces niet openbaar moeten zijn? Of is vertrouwelijkheid juist nodig om tot compromissen te komen?",
            "Formatie", "TK2023", LocalDateTime.of(2024, 2, 28, 9, 0));

        createForum(admin,
            "Wat vinden jullie van de opkomst bij TK2023?",
            "De opkomst lag dit jaar rond de 77%. Dat is hoger dan de vorige verkiezingen. Maar nog altijd stemt bijna een kwart van de kiesgerechtigden niet. Hoe zorgen we ervoor dat meer mensen hun stem laten horen? En maakt het stemmen per internet dat makkelijker?",
            "Stemgedrag", "TK2023", LocalDateTime.of(2023, 11, 30, 8, 30));

        createForum(admin,
            "Gaat het coalitieakkoord de koopkracht verbeteren?",
            "Veel kiezers stemden uit economische frustratie. Hogere huren, energiekosten en boodschappen drijven mensen naar extremere partijen. Maar de plannen in het coalitieakkoord zijn vaag. Gelooft u dat het nieuwe kabinet daadwerkelijk de koopkracht verbetert?",
            "Coalitie", "TK2023", LocalDateTime.of(2024, 3, 10, 15, 0));

        Reply f1r1 = createReply(f1, user1,
            "Ik had het zelf ook niet verwacht, maar achteraf gezien was er wel een duidelijke verschuiving zichtbaar in de peilingen de laatste week. Veel mensen gaven aan pas in het stemhokje te beslissen.",
            LocalDateTime.of(2023, 11, 23, 10, 30), null);

        Reply f1r2 = createReply(f1, user2,
            "De uitslag zegt veel over de frustratie onder Nederlanders. Mensen voelen zich niet gehoord door de gevestigde partijen. Of dat een goede reden is om op de PVV te stemmen, is een andere vraag.",
            LocalDateTime.of(2023, 11, 23, 12, 45), null);

        Reply f1r3 = createReply(f1, user3,
            "Ik vind het zorgwekkend. Een partij die de grondwet wil aanpassen om bepaalde groepen anders te behandelen, zou nooit zo groot mogen worden. Maar blijkbaar raakt die boodschap aan bij een grote groep kiezers.",
            LocalDateTime.of(2023, 11, 24, 9, 10), null);

        // Replies to replies on f1
        Reply f1r1a = createReply(f1, user2,
            "Klopt, die laatste week was echt opvallend. Ik denk dat het debat van donderdag ook een grote rol heeft gespeeld — Wilders was scherp en de rest leek niet goed voorbereid.",
            LocalDateTime.of(2023, 11, 23, 11, 15), f1r1);

        createReply(f1, admin,
            "Dat ben ik met je eens. En dat 'stemhokjegeheim' zorgt er ook voor dat mensen eerlijk aangeven wat ze echt denken pas als het erop aankomt.",
            LocalDateTime.of(2023, 11, 23, 13, 0), f1r1a);

        createReply(f1, user3,
            "Precies mijn gedachte. Maar frustratie is op zich een begrijpelijke reden om anders te stemmen — de vraag is of de PVV die frustratie ook echt kan omzetten in beleid.",
            LocalDateTime.of(2023, 11, 23, 14, 20), f1r2);

        createReply(f1, user1,
            "Dat is een terecht punt. Maar ik denk dat veel kiezers dat risico op de koop toe nemen — ze willen gewoon dat er iets verandert.",
            LocalDateTime.of(2023, 11, 24, 10, 5), f1r3);

        Reply f2r1 = createReply(f2, user1,
            "De VVD heeft bewezen dat ze met bijna iedereen kunnen samenwerken als het politiek uitkomt. Of dat verstandig is, weet ik niet, maar een kabinet zonder de PVV lijkt me nu onmogelijk.",
            LocalDateTime.of(2023, 11, 24, 16, 0), null);

        Reply f2r2 = createReply(f2, user2,
            "NSC is de enige partij die nog duidelijke grenzen stelt. Omtzigt heeft gelijk dat je niet zomaar met iedereen in zee gaat. Maar hij moet ook realistisch zijn: als je aan de kant blijft staan, verlies je ook invloed.",
            LocalDateTime.of(2023, 11, 25, 8, 30), null);

        createReply(f2, user3,
            "Ik ben benieuwd hoe lang zo'n coalitie stand houdt. Vier partijen met totaal verschillende agenda's... dat gaat vroeg of laat mis. Maar misschien leer ik het politiek te zwart-wit te bekijken.",
            LocalDateTime.of(2023, 11, 25, 11, 20), null);

        // Replies to replies on f2
        Reply f2r1a = createReply(f2, admin,
            "De VVD zit in een lastige positie. Meedoen riskeert hun imago, maar in de oppositie gaan betekent dat ze helemaal geen invloed hebben op het beleid.",
            LocalDateTime.of(2023, 11, 24, 17, 45), f2r1);

        createReply(f2, user3,
            "Precies dat dilemma maakt het interessant. Ik denk dat Yeşilgöz uiteindelijk kiest voor meedoen — ze heeft weinig keus.",
            LocalDateTime.of(2023, 11, 24, 19, 10), f2r1a);

        createReply(f2, user1,
            "Omtzigt speelt het slim. Door hoge eisen te stellen kan hij altijd zeggen dat hij voor beginselen stond, ook als het uiteindelijk toch misgaat.",
            LocalDateTime.of(2023, 11, 25, 9, 50), f2r2);
    }

    private Forum createForum(Account author, String title, String description, String type, String electionId, LocalDateTime dateCreated) {
        Forum forum = new Forum();
        forum.setAuthor(author);
        forum.setTitle(title);
        forum.setDescription(description);
        forum.setType(type);
        if (electionId != null) {
            Election election = electionRepository.findById(electionId);
            forum.setElection(election);
        }
        forum.setDateCreated(dateCreated);
        return forumRepository.save(forum);
    }

    private Reply createReply(Forum forum, Account author, String content, LocalDateTime dateCreated, Reply parentReply) {
        Reply reply = new Reply();
        reply.setForum(forum);
        reply.setAuthor(author);
        reply.setContent(content);
        reply.setDateCreated(dateCreated);
        reply.setParentReply(parentReply);
        return replyRepository.save(reply);
    }
}
