package com.sem3_5.elections.repository;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.Account.Role;
import com.sem3_5.elections.model.Forum;
import com.sem3_5.elections.model.Reply;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.util.ClassUtils.getUserClass;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private EntityRepository<Account> accountsRepo;

    @Autowired
    private ForumRepository forumRepository;

    @Autowired
    private ReplyRepository replyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        System.out.println("Running CommandLine Startup");
        List<Account> accounts = createInitialAccounts();
        createInitialForumsAndReplies(accounts);

        System.out.println("Injected accounts from " +
                (this.accountsRepo != null ? getUserClass(this.accountsRepo.getClass()).getName() : "none"));
    }

    private List<Account> createInitialAccounts() {
        List<Account> accounts = this.accountsRepo.findAll();
        if (!accounts.isEmpty()) return accounts;

        System.out.println("Configuring some initial accounts in the repository");
        String encodedPassword = passwordEncoder.encode("welcome");

        Account admin = new Account("admin@hva.nl", "Admin");
        admin.setHashedPassword(encodedPassword);
        admin.setRole(Role.ADMIN);
        accounts.add(this.accountsRepo.save(admin));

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
            System.out.println("Added account: " + a + " (initial password = 'welcome')");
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
            "Uitslag", LocalDateTime.of(2023, 11, 23, 9, 15));

        Forum f2 = createForum(admin,
            "Is de PVV te extreem voor een stabiele coalitie?",
            "Nu de PVV de grootste is geworden, is de vraag of andere partijen bereid zijn om met Wilders samen te werken. VVD, NSC en BBB lijken open te staan, maar is een dergelijke coalitie wel werkbaar op de lange termijn? Wat zijn jullie gedachten?",
            "Coalitie", LocalDateTime.of(2023, 11, 24, 14, 30));

        createForum(admin,
            "De formatie duurt te lang — wie is verantwoordelijk?",
            "We zijn inmiddels maanden verder en er is nog steeds geen nieuw kabinet. De onderhandelingen lijken steeds opnieuw vast te lopen. Wie draagt hiervoor de verantwoordelijkheid? En hoe lang kan dit nog doorgaan voordat het schadelijk wordt voor Nederland?",
            "Formatie", LocalDateTime.of(2024, 1, 10, 11, 0));

        createForum(admin,
            "Waarom stemt de jeugd anders dan ouderen?",
            "Uit exitpolls bleek duidelijk dat jongeren massaal anders stemden dan de oudere generaties. Jongeren kozen vaker voor GroenLinks-PvdA of D66, terwijl ouderen meer op PVV of VVD stemden. Hoe verklaren jullie dit verschil? Heeft het te maken met sociale media, onderwijs of iets anders?",
            "Stemgedrag", LocalDateTime.of(2023, 11, 25, 16, 45));

        createForum(admin,
            "NSC als scharnierpunt in de formatie — wat vinden jullie?",
            "Nieuw Sociaal Contract van Pieter Omtzigt lijkt de sleutelrol te spelen in de formatie. Ze willen bestuurlijke vernieuwing en stellen harde eisen aan een coalitieakkoord. Is NSC terecht zo kritisch, of blokkeren ze onnodig de vorming van een nieuw kabinet?",
            "Formatie", LocalDateTime.of(2024, 1, 18, 10, 20));

        createForum(admin,
            "Heeft GroenLinks-PvdA een toekomst na TK2023?",
            "De samenwerking tussen GroenLinks en PvdA leverde de op één na grootste partij op, maar ze blijven in de oppositie. Was de fusie een slimme zet? En wat moeten ze nu doen om relevant te blijven? Kunnen ze de progressieve kiezers vasthouden?",
            "Partijen", LocalDateTime.of(2023, 12, 5, 13, 0));

        createForum(admin,
            "Regionale verschillen in stemgedrag — valt het jullie op?",
            "Wie de kaart van Nederland erbij pakt, ziet grote regionale verschillen. In de Randstad wordt heel anders gestemd dan in Zeeland of Limburg. Hoe komt dit? En zegt dit iets over de kloof tussen stad en platteland in ons land?",
            "Stemgedrag", LocalDateTime.of(2023, 11, 28, 9, 0));

        createForum(admin,
            "BBB in de coalitie: goed of slecht voor het platteland?",
            "BoerBurgerBeweging deed het goed bij de verkiezingen en lijkt deel uit te maken van de onderhandelingen. Aan de ene kant goed voor de agrarische sector, maar heeft BBB ook een duidelijk programma op andere beleidsterreinen? Wat verwachten jullie van hun rol?",
            "Coalitie", LocalDateTime.of(2023, 12, 12, 15, 30));

        createForum(admin,
            "Waarom waren de peilingen zo ver naast de werkelijkheid?",
            "Vrijwel alle peilingen voorspelden een veel kleiner verschil tussen de partijen. De PVV schoot er uiteindelijk ver bovenuit. Hoe kan het dat peilingbureaus er zo naast zaten? Speelt het \"stemhokjegeheim\" een rol, of is er iets anders aan de hand?",
            "Uitslag", LocalDateTime.of(2023, 11, 26, 18, 0));

        createForum(admin,
            "Wat moet de VVD doen om te overleven?",
            "De VVD verloor fors bij TK2023. Dilan Yeşilgöz werd fractievoorzitter maar staat nu voor een enorme uitdaging. Moet de VVD meer naar het midden bewegen, of juist scherper worden aan de rechterkant? En is deelname aan een kabinet-Wilders slim of zelfdestructief?",
            "Partijen", LocalDateTime.of(2024, 1, 2, 12, 0));

        createReply(f1, user1,
            "Ik had het zelf ook niet verwacht, maar achteraf gezien was er wel een duidelijke verschuiving zichtbaar in de peilingen de laatste week. Veel mensen gaven aan pas in het stemhokje te beslissen.",
            LocalDateTime.of(2023, 11, 23, 10, 30));

        createReply(f1, user2,
            "De uitslag zegt veel over de frustratie onder Nederlanders. Mensen voelen zich niet gehoord door de gevestigde partijen. Of dat een goede reden is om op de PVV te stemmen, is een andere vraag.",
            LocalDateTime.of(2023, 11, 23, 12, 45));

        createReply(f1, user3,
            "Ik vind het zorgwekkend. Een partij die de grondwet wil aanpassen om bepaalde groepen anders te behandelen, zou nooit zo groot mogen worden. Maar blijkbaar raakt die boodschap aan bij een grote groep kiezers.",
            LocalDateTime.of(2023, 11, 24, 9, 10));

        createReply(f2, user1,
            "De VVD heeft bewezen dat ze met bijna iedereen kunnen samenwerken als het politiek uitkomt. Of dat verstandig is, weet ik niet, maar een kabinet zonder de PVV lijkt me nu onmogelijk.",
            LocalDateTime.of(2023, 11, 24, 16, 0));

        createReply(f2, user2,
            "NSC is de enige partij die nog duidelijke grenzen stelt. Omtzigt heeft gelijk dat je niet zomaar met iedereen in zee gaat. Maar hij moet ook realistisch zijn: als je aan de kant blijft staan, verlies je ook invloed.",
            LocalDateTime.of(2023, 11, 25, 8, 30));

        createReply(f2, user3,
            "Ik ben benieuwd hoe lang zo'n coalitie stand houdt. Vier partijen met totaal verschillende agenda's... dat gaat vroeg of laat mis. Maar misschien leer ik het politiek te zwart-wit te bekijken.",
            LocalDateTime.of(2023, 11, 25, 11, 20));
    }

    private Forum createForum(Account author, String title, String description, String type, LocalDateTime dateCreated) {
        Forum forum = new Forum();
        forum.setAuthor(author);
        forum.setTitle(title);
        forum.setDescription(description);
        forum.setType(type);
        forum.setDateCreated(dateCreated);
        return forumRepository.save(forum);
    }

    private void createReply(Forum forum, Account author, String content, LocalDateTime dateCreated) {
        Reply reply = new Reply();
        reply.setForum(forum);
        reply.setAuthor(author);
        reply.setContent(content);
        reply.setDateCreated(dateCreated);
        replyRepository.save(reply);
    }
}
