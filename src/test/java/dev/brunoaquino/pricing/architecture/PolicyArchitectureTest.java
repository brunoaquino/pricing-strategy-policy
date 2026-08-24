package dev.brunoaquino.pricing.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class PolicyArchitectureTest {

    private static JavaClasses classes;

    @BeforeAll
    static void importProductionClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("dev.brunoaquino.pricing");
    }

    @Test
    void checkoutDoesNotDependOnConcretePolicies() {
        noClasses()
                .that().resideInAPackage("..application..")
                .should().dependOnClassesThat().resideInAPackage("..policy..")
                .because("adding a policy must not require editing checkout. Wire it in config/.")
                .check(classes);
    }

    @Test
    void domainStaysOffSpring() {
        noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAPackage("org.springframework..")
                .check(classes);
    }

    @Test
    void applicationStaysOffSpringAndAdapters() {
        noClasses()
                .that().resideInAPackage("..application..")
                .should().dependOnClassesThat().resideInAPackage("org.springframework..")
                .check(classes);
        noClasses()
                .that().resideInAPackage("..application..")
                .should().dependOnClassesThat().resideInAPackage("..adapter..")
                .check(classes);
    }

    @Test
    void policiesStayOffSpring() {
        noClasses()
                .that().resideInAPackage("..policy..")
                .should().dependOnClassesThat().resideInAPackage("org.springframework..")
                .because("a policy is a rule, not a bean discovered by classpath scan.")
                .check(classes);
    }

    @Test
    void domainAndApplicationAreNotSpringBeans() {
        noClasses()
                .that().resideInAnyPackage("..domain..", "..application..", "..policy..")
                .should().beAnnotatedWith(Service.class)
                .orShould().beAnnotatedWith(Component.class)
                .orShould().beAnnotatedWith(Repository.class)
                .because("the composition root in config/ is the only place that orders policies.")
                .check(classes);
    }
}
