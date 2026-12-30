/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Stores Java practice and boss questions for the console game.
 */

package m7b;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** 60 curriculum questions across five tiers, plus five milestone boss questions.  Author: Joshua Arvind. */
public final class ChallengeBank {
    private final List<JavaChallenge> all = new ArrayList<>();
    private final List<JavaChallenge> unused = new ArrayList<>();
    private final List<JavaChallenge> bosses = new ArrayList<>();
    private final Random random;

    /** Creates the question bank and fills it with practice and boss questions. */
    /**
     * Creates a new challenge bank object.
     * @params random the random used by this method
     */
    public ChallengeBank(Random random) {
        if (random == null) throw new IllegalArgumentException("Random source is required.");
        this.random = random;
        // Fill the question lists when the game starts.
        loadQuestions();
    }
    // Handles the size operation.
    /**
     * Handles size.
     * @params none
     * @returns the result of this operation
     */
    public int size() { return all.size(); }
    // Handles the boss count operation.
    /**
     * Handles boss count.
     * @params none
     * @returns the result of this operation
     */
    public int bossCount() { return bosses.size(); }
    /** Converts the current level to one of five curriculum difficulties. */
    /**
     * Handles tier for level.
     * @params level the level used by this method
     * @returns the result of this operation
     */
    public static int tierForLevel(int level) {
        if (level < 1 || level > 50) throw new IllegalArgumentException("Level must be 1 to 50.");
        return level < 10 ? 1 : level < 20 ? 2 : level < 30 ? 3 : level < 40 ? 4 : 5;
    }
    /** Picks an unused question at the right difficulty, resetting when needed. */
    /**
     * Handles next question.
     * @params level the level used by this method
     * @returns the result of this operation
     */
    public JavaChallenge nextQuestion(int level) {
        int tier = tierForLevel(level);
        // Build a temporary list using only unused questions at this difficulty.
        List<JavaChallenge> eligible = new ArrayList<>();
        for (JavaChallenge q : unused) if (q.getTier() == tier) eligible.add(q);
        // After all questions in a tier are used, start a new round for that tier.
        if (eligible.isEmpty()) {
            for (JavaChallenge q : all) if (q.getTier() == tier) {
                unused.add(q);
                eligible.add(q);
            }
        }
        // Removing the chosen question prevents an immediate repeat in this round.
        JavaChallenge chosen = eligible.get(random.nextInt(eligible.size()));
        // Remove the chosen question from the unused list until its tier resets.
        unused.remove(chosen);
        return chosen;
    }
    /** Returns the fixed challenge for one of the five milestone bosses. */
    /**
     * Handles boss question.
     * @params bossNumber the boss Number used by this method
     * @returns the result of this operation
     */
    public JavaChallenge bossQuestion(int bossNumber) {
        if (bossNumber < 1 || bossNumber > 5) throw new IllegalArgumentException("Boss number must be 1-5.");
        return bosses.get(bossNumber - 1);
    }
    // Adds the current value.
    /**
     * Handles add.
     * @params tier the tier used by this method
     * @params question the question used by this method
     * @params a the a used by this method
     * @params b the b used by this method
     * @params c the c used by this method
     * @params answer the answer used by this method
     * @params hint the hint used by this method
     * @params explanation the explanation used by this method
     */
    private void add(int tier, String question, String a, String b, String c, int answer, String hint, String explanation) {
        JavaChallenge q = new JavaChallenge(tier, question, List.of(a,b,c), answer, hint, explanation);
        all.add(q); unused.add(q);
    }
    // Handles the boss operation.
    /**
     * Handles boss.
     * @params tier the tier used by this method
     * @params question the question used by this method
     * @params a the a used by this method
     * @params b the b used by this method
     * @params c the c used by this method
     * @params answer the answer used by this method
     * @params hint the hint used by this method
     * @params explanation the explanation used by this method
     * @returns none
     */
    private void boss(int tier, String question, String a, String b, String c, int answer, String hint, String explanation) {
        // Store boss questions separately so each milestone uses a fixed challenge.
        bosses.add(new JavaChallenge(tier, question, List.of(a,b,c), answer, hint, explanation));
    }
    /** Builds the built-in curriculum; no internet service is required. */
    /**
     * Handles load questions.
     * @params none
     * @returns none
     */
    private void loadQuestions() {
        // Tier 1: level 1-9, variables, types, expressions, basic output.
        add(1,"Which type stores a whole number?","String","int","boolean",2,"Think of integers.","int stores whole numbers.");
        add(1,"What is 3 + 2?","5","32","6",1,"+ adds numbers.","The result is 5.");
        add(1,"What ends most Java statements?",":",";","?",2,"A dot above a comma.","A semicolon normally ends a statement.");
        add(1,"What values can a boolean store?","true or false","any sentence","decimals only",1,"There are two values.","A boolean is true or false.");
        add(1,"Which type stores text?","int","double","String",3,"Think of characters together.","String stores text.");
        add(1,"What prints a line to the console?","System.out.println()","System.read()","Console.printText()",1,"It starts with System.out.","System.out.println prints a line.");
        add(1,"Which operator assigns a value?","==","=","!=",2,"One equals sign.","= assigns a value.");
        add(1,"Which symbol starts a single-line comment?","//","**","##",1,"Two slashes.","// starts a single-line comment.");
        add(1,"Which is a valid variable name?","2dogs","myDogs","my-dogs",2,"Names cannot start with digits or use hyphens.","myDogs is a valid identifier.");
        add(1,"What is 4 * 3?","7","12","43",2,"Multiplication uses *.","4 * 3 is 12.");
        add(1,"Which type commonly holds decimal numbers?","double","boolean","char",1,"It is a floating-point type.","double stores decimal numbers.");
        add(1,"Which type holds one character?","String","int","char",3,"It has four letters.","char holds one UTF-16 code unit.");
        // Tier 2: level 10-19, decisions and operators.
        add(2,"Which keyword begins a decision statement?","if","import","class",1,"If something is true...","if starts a conditional.");
        add(2,"What does x++ do?","Adds one to x","Subtracts one","Squares x",1,"A shortcut for x = x + 1.","x++ adds one.");
        add(2,"What does 7 / 2 produce when both are int?","3.5","4","3",3,"Integer division has no fraction.","It produces 3.");
        add(2,"What keyword provides another branch after if?","else","another","then",1,"It means otherwise.","else handles the other branch.");
        add(2,"What does == test on two int values?","Equality","Assignment","Addition",1,"Two equal signs.","== compares values.");
        add(2,"What does != mean?","Becomes","Not equal","Greater than",2,"An exclamation means not.","!= tests inequality.");
        add(2,"What is 8 % 3?","2","3","1",1,"% gives the remainder.","8 divided by 3 leaves remainder 2.");
        add(2,"Which operator means logical AND?","||","&&","!!",2,"Two ampersands.","&& joins two conditions with AND.");
        add(2,"Which operator means logical OR?","||","&&","==",1,"Two vertical bars.","|| joins alternatives with OR.");
        add(2,"What is 5 > 3?","false","true","5",2,"Five is bigger than three.","The comparison is true.");
        add(2,"What is !true?","false","true","null",1,"! negates a boolean.","Not true is false.");
        add(2,"Which keyword can select among cases?","switch","choose","option",1,"Think of a light switch.","switch selects among cases.");
        // Tier 3: level 20-29, loops, arrays, collections.
        add(3,"What is the first array index?","1","-1","0",3,"Arrays start at zero.","The first index is 0.");
        add(3,"Which loop repeats while a condition is true?","while","return","new",1,"Think during.","while repeats when its condition is true.");
        add(3,"Which statement exits a loop early?","next","break","loop",2,"Break out.","break exits the loop.");
        add(3,"Which collection can grow when adding items?","int[]","ArrayList","char",2,"It has List in its name.","ArrayList resizes dynamically.");
        add(3,"What is the length of new int[4]?","3","4","5",2,"The number is in the brackets.","The array has 4 elements.");
        add(3,"Which keyword skips to the next loop iteration?","continue","skip","next",1,"Think keep going.","continue jumps to the next iteration.");
        add(3,"How many times does for(int i=0;i<3;i++) run?","2","3","4",2,"Count 0, 1, 2.","Three iterations occur.");
        add(3,"How do you get an array's size?","array.size()","array.length","array.count",2,"No parentheses.","Arrays have a length field.");
        add(3,"How do you add to an ArrayList named list?","list.add(item)","list.push(item)","list.append(item)",1,"The method is add.","ArrayList uses add.");
        add(3,"What does a for-each loop visit?","Every element","Only first element","Only last element",1,"It loops through a collection.","A for-each loop visits all elements.");
        add(3,"What happens if you access arr[arr.length]?","First item","Out of bounds","Last item",2,"Last valid index is length - 1.","Accessing index length causes an exception.");
        add(3,"Which class helps create random values?","Scanner","Random","String",2,"Its name means chance.","java.util.Random generates pseudorandom values.");
        // Tier 4: level 30-39, methods, objects, constructors.
        add(4,"What does new do?","Deletes a class","Creates an object","Stops a loop",2,"Makes a new instance.","new constructs objects.");
        add(4,"Which method gets a String's number of characters?","sizeOf()","length()","count()",2,"Length is a real word.","String.length() gives the number of UTF-16 code units.");
        add(4,"Which keyword declares a method returns no value?","null","void","static",2,"It means no result.","void means no returned value.");
        add(4,"What is 2 * (3 + 1)?","8","7","6",1,"Parentheses first.","The answer is 8.");
        add(4,"What does return do?","Ends method, optionally giving a value","Begins class","Repeats loop",1,"It returns to the caller.","return exits the current method.");
        add(4,"What does a constructor do?","Initializes a new object","Deletes an object","Creates a loop",1,"It runs with new.","Constructors initialize instances.");
        add(4,"What does this refer to inside an instance method?","Current object","Parent package","Main method",1,"The object you are in.","this points to the current object.");
        add(4,"What does static mean for a field?","Shared by class","Private always","Cannot change",1,"It belongs to the class.","A static field belongs to its class rather than each instance.");
        add(4,"What does Math.max(3,7) give?","3","7","10",2,"The larger value.","Math.max returns 7.");
        add(4,"What do method parameters receive?","Arguments","Comments","Imports",1,"Information passed into a method.","Parameters receive arguments.");
        add(4,"Which keyword declares a Java class?","class","type","object",1,"It's literally class.","class declares a class.");
        add(4,"Which method compares String contents?","equals()","== always","sameText()",1,"Use the equals method.","equals compares String contents.");
        // Tier 5: level 40-50, encapsulation, inheritance, interfaces.
        add(5,"Which keyword makes a subclass?","extends","inherits","connects",1,"A child extends a parent.","extends defines inheritance.");
        add(5,"Which keyword says a class follows an interface?","extends","implements","interfaceOf",2,"Classes implement interfaces.","implements declares an interface implementation.");
        add(5,"Which access modifier hides a field outside its class?","public","protected","private",3,"Keep fields private.","private limits access to the declaring class.");
        add(5,"What happens when an overridden instance method is called?","It is ignored","Object's subclass version runs","Always crashes",2,"Polymorphism chooses implementation.","Java dispatches to the object's override.");
        add(5,"What annotation marks an overriding method?","@Override","@Repeat","@InheritedMethod",1,"Override is in the name.","@Override checks that a method overrides or implements another.");
        add(5,"Can an abstract class be directly instantiated with new?","Yes","No","Only twice",2,"It is incomplete.","An abstract class cannot be instantiated directly.");
        add(5,"What is encapsulation?","Protecting state behind methods","Making loops infinite","Avoiding constructors",1,"Think data protection.","Encapsulation groups state and controls access.");
        add(5,"Can a class implement more than one interface?","Yes","No","Only if abstract",1,"Java permits many interfaces.","A Java class can implement multiple interfaces.");
        add(5,"What is polymorphism?","Different objects share a common type","A single variable type","A special loop",1,"One interface, many implementations.","Different object types can respond via a shared type.");
        add(5,"What keyword invokes a superclass constructor?","super","parent","base",1,"Think superclass.","super(...) calls the parent constructor.");
        add(5,"Which modifier prevents overriding a method?","final","privateClass","staticOnly",1,"It means cannot be changed.","final methods cannot be overridden.");
        add(5,"What is an interface used for?","Declaring a behavior contract","Storing only numbers","Printing automatically",1,"Classes agree to support methods.","Interfaces describe behaviors implementations provide.");
        // Boss quizzes are separate so their milestone test is always available.
        boss(1,"BOSS 10: What does int total = 4 + 6; store?","10","46","0",1,"Add the numbers.","total holds 10.");
        boss(2,"BOSS 20: What is (5 > 2) && (2 > 9)?","true","false","5",2,"One condition is false.","AND is true only when both conditions are true.");
        boss(3,"BOSS 30: How many elements are in new String[6]?","5","7","6",3,"The size is specified inside brackets.","The array holds 6 elements.");
        boss(4,"BOSS 40: Which keyword returns a result from a method?","return","break","new",1,"It sends a value back.","return sends a value to the caller.");
        boss(5,"FINAL BOSS 50: Which describes overriding?","Same method name with different parameters","Subclass supplies its own inherited method implementation","A method is private",2,"Think child class changing behavior.","Overriding provides a subclass-specific method implementation.");
    }
}
