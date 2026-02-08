package com.cirms.examples.inheritance;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.cirms.model.Officer;
import com.cirms.model.Detective;
import com.cirms.model.PatrolOfficer;
import com.cirms.model.Case;

/**
 * Demo class to demonstrate inheritance, polymorphism, abstract classes,
 * method overriding, and the 'super' keyword
 */
public class InheritanceDemo {

    public static void main(String[] args) {
        System.out.println("Inheritance and Polymorphism Demo");
        System.out.println("=================================");
        
        // First demonstrate with simple inheritance hierarchy
        System.out.println("\nBasic Inheritance Example:");
        System.out.println("--------------------------");
        
        // Create an Officer (using the demo version)
        com.cirms.examples.inheritance.Officer demoOfficer = new com.cirms.examples.inheritance.Officer(
            "John", "Smith", 35, 
            "12345", "Detective", "Homicide"
        );
        
        // Create some Suspects
        Suspect suspect1 = new Suspect("James", "Wilson", 28, true, 7);
        suspect1.addCrime("Robbery");
        suspect1.addCrime("Assault");
        suspect1.addAlias("Jimmy the Snake");
        
        Suspect suspect2 = new Suspect("Lisa", "Rodriguez", 22);
        suspect2.addCrime("Fraud");
        suspect2.setWanted(false);
        
        // Demonstrate polymorphism with a list of Person objects
        System.out.println("\nDemonstrating Polymorphism with Simple Classes:");
        System.out.println("-----------------------------------------------");
        
        List<Person> people = new ArrayList<>();
        people.add(demoOfficer);
        people.add(suspect1);
        people.add(suspect2);
        
        // Process all Person objects generically
        for (Person person : people) {
            System.out.println("Name: " + person.getFullName());
            System.out.println("Role: " + person.getRole()); // polymorphic call
            System.out.println("Adult: " + (person.isAdult() ? "Yes" : "No"));
            System.out.println("Details: " + person.toString()); // polymorphic call
            System.out.println();
        }
        
        // Demonstrate specific behavior of Officer
        System.out.println("\nDemo Officer Specific Behavior:");
        System.out.println("-------------------------------");
        demoOfficer.patrol();
        demoOfficer.arrestSuspect(suspect1.getFullName());
        
        // Demonstrate specific behavior of Suspect
        System.out.println("\nSuspect Specific Behavior:");
        System.out.println("--------------------------");
        System.out.println("Suspect 1 danger level: " + suspect1.getDangerLevel() + 
                           " (" + suspect1.getDangerDescription() + ")");
        
        System.out.println("Checking aliases for suspect 1:");
        String[] namesToCheck = {"John Doe", "Jimmy the Snake", "James Wilson"};
        for (String name : namesToCheck) {
            if (suspect1.matchesAlias(name)) {
                System.out.println("- Match found: " + name);
            } else {
                System.out.println("- No match: " + name);
            }
        }
        
        // Now demonstrate with the actual CIRMS officer hierarchy
        System.out.println("\n\nCIRMS Officer Inheritance Hierarchy:");
        System.out.println("-------------------------------------");
        
        // Create a base Officer
        Officer baseOfficer = new Officer();
        baseOfficer.setFirstName("Michael");
        baseOfficer.setLastName("Johnson");
        baseOfficer.setBadgeNumber("O-7890");
        baseOfficer.setRank("Officer");
        baseOfficer.setDepartment("General Duty");
        
        // Create a Detective (extends Officer)
        Detective detective = new Detective();
        detective.setFirstName("Sarah");
        detective.setLastName("Chen");
        detective.setBadgeNumber("D-1234");
        detective.setRank("Detective");
        detective.setDepartment("Homicide");
        detective.setSpecialization("Violent Crimes");
        detective.setYearsExperience(8);
        detective.setSolvedCases(42);
        
        // Create a PatrolOfficer (extends Officer)
        PatrolOfficer patrolOfficer = new PatrolOfficer();
        patrolOfficer.setFirstName("Robert");
        patrolOfficer.setLastName("Garcia");
        patrolOfficer.setBadgeNumber("P-5678");
        patrolOfficer.setRank("Patrol Officer");
        patrolOfficer.setDepartment("East District");
        patrolOfficer.setPatrolArea("Downtown");
        patrolOfficer.setVehicleId("V-123");
        patrolOfficer.setArrestsMade(27);
        patrolOfficer.setOnDuty(true);
        patrolOfficer.addSpecialTraining("Crisis Management");
        
        // Create a case and assign to officers
        Case activeCase = new Case();
        activeCase.setCaseNumber("C-2023-001");
        activeCase.setTitle("Bank Robbery Investigation");
        activeCase.setDescription("Armed robbery at First National Bank");
        activeCase.setStatus("Active");
        
        // Assign case to officers
        baseOfficer.assignCase(activeCase);
        detective.assignCase(activeCase);
        patrolOfficer.assignCase(activeCase);
        
        // Demonstrate polymorphism with CIRMS officers
        System.out.println("\nDemonstrating Polymorphism with CIRMS Officers:");
        System.out.println("-------------------------------------------------");
        
        List<Officer> officers = new ArrayList<>();
        officers.add(baseOfficer);
        officers.add(detective);
        officers.add(patrolOfficer);
        
        for (Officer officer : officers) {
            System.out.println("Officer: " + officer.getFullName());
            System.out.println("Badge: " + officer.getBadgeNumber());
            System.out.println("Rank: " + officer.getRank());
            System.out.println("Department: " + officer.getDepartment());
            System.out.println("Type: " + officer.getClass().getSimpleName());
            System.out.println("Assigned Cases: " + officer.getAssignedCases().size());
            System.out.println();
            
            // Show type-specific details using instanceof
            if (officer instanceof Detective) {
                Detective det = (Detective) officer;
                System.out.println("Detective Specialization: " + det.getSpecialization());
                System.out.println("Cases Solved: " + det.getSolvedCases());
            } 
            else if (officer instanceof PatrolOfficer) {
                PatrolOfficer po = (PatrolOfficer) officer;
                System.out.println("Patrol Area: " + po.getPatrolArea());
                System.out.println("On Duty: " + (po.isOnDuty() ? "Yes" : "No"));
                System.out.println("Special Training: " + po.getSpecialTraining());
            }
            System.out.println();
        }
        
        // Demonstrate final keyword and inheritance
        System.out.println("\nDemonstrating Final and Inheritance:");
        System.out.println("-----------------------------------");
        
        // Create a FinalDemo object
        FinalDemo finalDemo = new FinalDemo();
        finalDemo.demonstrateFinal();
    }
}

/**
 * Inner class to demonstrate the 'final' keyword
 */
class FinalDemo {
    // Final variable (constant)
    public final int MAX_SUSPECTS = 100;
    
    // Final method that cannot be overridden
    public final void cannotBeOverridden() {
        System.out.println("This method cannot be overridden in subclasses.");
    }
    
    public void demonstrateFinal() {
        System.out.println("Final variable MAX_SUSPECTS = " + MAX_SUSPECTS);
        
        // Try to modify final variable - this would cause a compile error
        // MAX_SUSPECTS = 200; // Uncommenting this line would cause a compile error
        
        cannotBeOverridden();
        
        System.out.println("Final classes cannot be extended (e.g., java.lang.String)");
    }
}

// This class cannot extend String because String is final
// Uncommenting this would cause a compile error:
/*
class MyString extends String {
    // This is not allowed because String is final
}
*/ 