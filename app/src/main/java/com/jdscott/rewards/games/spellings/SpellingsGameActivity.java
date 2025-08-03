package com.jdscott.rewards.games.spellings;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.jdscott.rewards.R;
import com.jdscott.rewards.core.Constants;
import com.jdscott.rewards.data.AppDatabase;
import com.jdscott.rewards.data.entity.DictionaryWord;
import com.jdscott.rewards.data.entity.GameSession;
import com.jdscott.rewards.rewards.RewardsEngine;

import java.util.ArrayList;
import java.util.Random;

/**
 * Spellings Game Activity for Children's Rewards App
 * 
 * This activity provides an interactive spelling game with multiple difficulty levels.
 * Players can choose between Easy, Medium, and Hard difficulties, with words of
 * appropriate length for each level. The game uses a built-in dictionary of real words.
 * 
 * Features include:
 * - Difficulty selection (Easy: 3-5 letters, Medium: 6-8 letters, Hard: 9+ letters)
 * - Random mode for mixed difficulty
 * - Real word dictionary
 * - Proper scoring (1 point per 10 correct answers)
 * - Progress tracking and statistics
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */
public class SpellingsGameActivity extends AppCompatActivity {
    
    /** Database instance for game data persistence */
    private AppDatabase database;
    
    /** Shared preferences for user session management */
    private SharedPreferences preferences;
    
    /** Rewards engine for point management */
    private RewardsEngine rewardsEngine;
    
    /** Random number generator for word selection */
    private Random random;
    
    // UI Components
    private TextView wordTextView;
    private TextView scoreTextView;
    private TextView levelTextView;
    private TextView statsTextView;
    private TextView nextRewardTextView;
    private Button[] letterButtons;
    private Button difficultyButton;
    private Button newWordButton;
    private Button checkButton;
    private Button clearButton;
    private Button voiceButton;
    
    // Game State
    private int currentScore = 0;
    private int questionsAnswered = 0;
    private int correctAnswers = 0;
    private int currentStreak = 0;
    private String currentDifficulty = "Easy";
    private String currentWord = "";
    private String currentSpelling = "";
    private StringBuilder userSpelling = new StringBuilder();
    private String revealedLetter = "";
    private int revealedPosition = 0;
    private int missingLettersCount = 0;
    
    // Dictionary of words by difficulty
    private static final String[] EASY_WORDS = {
        "cat", "dog", "hat", "run", "big", "red", "sun", "map", "cup", "pen",
        "box", "key", "day", "boy", "girl", "book", "tree", "fish", "bird", "home",
        "ball", "star", "moon", "rain", "snow", "wind", "fire", "water", "earth", "air",
        "cow", "pig", "hen", "bat", "fan", "man", "bag", "top", "mat", "leg",
        "arm", "toe", "ear", "eye", "lip", "jaw", "bus", "car", "van", "bike",
        "road", "hill", "rock", "sand", "mud", "ice", "cake", "milk", "tea", "jam",
        "egg", "pea", "bean", "corn", "rice", "pan", "pot", "fork", "spoon", "cup",
        "sock", "shoe", "hat", "coat", "jeans", "belt", "shirt", "ring", "watch", "box",
        "bell", "drum", "horn", "bell", "flag", "rope", "net", "goal", "game", "ball",
        "kick", "hit", "run", "win", "lose", "draw", "team", "fun", "play", "toy",
        "doll", "bear", "duck", "frog", "ant", "bee", "bug", "mop", "broom", "soap",
        "bath", "wash", "dry", "clean", "mess", "tidy", "room", "wall", "door", "lock",
        "key", "box", "bin", "bag", "note", "list", "pen", "ink", "pad", "book",
        "desk", "lamp", "bed", "crib", "mat", "rug", "light", "dark", "cold", "hot",
        "fast", "slow", "high", "low", "up", "down", "left", "right", "open", "close",
        "yes", "no", "stop", "go", "come", "look", "see", "say", "walk", "jump",
        "sit", "stand", "sleep", "eat", "drink", "smile", "laugh", "cry", "hug", "kiss",
        "near", "far", "here", "there", "this", "that", "these", "those", "first", "last",
        "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
        "mom", "dad", "pet", "toy", "bag", "cup", "bed", "pan", "pot", "net",
        "ant", "bag", "bat", "bed", "bee", "bell", "bike", "bin", "blue", "boat",
        "book", "box", "boy", "bus", "cake", "car", "cat", "chair", "chop", "cold",
        "cook", "cow", "cup", "dad", "day", "dig", "dog", "door", "dot", "dry",
        "ear", "egg", "eye", "fan", "fat", "fig", "fish", "flag", "flat", "fog",
        "fox", "fun", "gap", "gas", "go", "gum", "gun", "hat", "hen", "hill",
        "hop", "hot", "ice", "jam", "jet", "jog", "joy", "jug", "jump", "key",
        "kid", "kit", "lap", "leg", "lid", "lip", "log", "man", "map", "mat",
        "mop", "mud", "net", "no", "nose", "nut", "oil", "old", "one", "owl",
        "pan", "pen", "pet", "pig", "pin", "pot", "pup", "rag", "rat", "red",
        "rip", "rod", "rug", "run", "sad", "sea", "see", "sit", "six", "sky"
    };
    
    private static final String[] HARD_WORDS = {
        "beautiful", "wonderful", "excellent", "fantastic", "amazing", "incredible",
        "delicious", "comfortable", "interesting", "important", "necessary", "difficult",
        "challenge", "adventure", "experience", "knowledge", "education", "information",
        "celebration", "imagination", "creativity", "curiosity", "generosity", "happiness",
        "friendship", "leadership", "partnership", "relationship", "understanding", "appreciation",
        "responsibility", "environment", "architecture", "communication", "transportation", "organization",
        "representation", "cooperation", "mathematics", "electricity", "engineering", "programming",
        "biodiversity", "conservation", "globalization", "civilization", "experiment", "observation",
        "interpretation", "expression", "revolution", "constitution", "government", "parliament",
        "democracy", "philosophy", "psychology", "biology", "chemistry", "physics",
        "geography", "literature", "anthropology", "archaeology", "sustainability", "reliability",
        "vocabulary", "punctuation", "pronunciation", "comprehension", "measurement", "achievement",
        "comparison", "translation", "transportation", "reproduction", "celebration", "independence",
        "declaration", "participation", "collaboration", "determination", "identification", "clarification",
        "modification", "multiplication", "transformation", "investigation", "improvement", "presentation",
        "announcement", "accommodation", "recommendation", "implementation", "authentication", "qualification",
        "exaggeration", "experimentation", "establishment", "relationship", "accomplishment", "entrepreneurship",
        "environmentalist", "transparency", "accountability", "confidentiality", "documentation", "simplification",
        "fortification", "acceleration", "colonization", "industrialization", "commercialization", "fertilization",
        "magnetization", "international", "intercontinental", "hypothetical", "pharmaceutical", "architectural",
        "conversational", "investigative", "representative", "educational", "improvisation", "mathematical",
        "technological", "environmental", "experimental", "administration", "illustration", "discrimination",
        "accreditation", "authorization", "appreciation", "confrontation", "reconciliation", "jurisdiction",
        "abbreviation", "abstinence", "accelerometer", "acclimatization", "accommodation", "accountancy", "accusation", "achievement", "acknowledgment", "acquaintance",
        "adaptability", "adjustment", "administration", "advocacy", "aerospace", "allegiance", "alteration", "ambidextrous", "annihilation", "announcement",
        "antagonism", "anthropology", "antioxidant", "apologetic", "apostrophe", "archeologist", "articulation", "assassination", "astrophysics", "authorization",
        "bacteriology", "benevolence", "bioinformatics", "biomechanics", "biotechnology", "cartography", "circumference", "clarification", "classification", "coexistence",
        "colonization", "commendation", "compartment", "complementary", "comprehension", "concatenation", "condensation", "configuration", "conglomerate", "connotation",
        "constellation", "constituent", "contamination", "continuation", "conversational", "cooperation", "correspondence", "decontamination", "dehydration", "demonstration",
        "denomination", "denunciation", "depopulation", "determination", "deterioration", "differentiation", "diminutive", "directional", "discouragement", "discrimination",
        "dissemination", "documentation", "educational", "effectiveness", "electromagnet", "elementary", "elucidation", "emancipation", "enlightenment", "entertainment",
        "environmental", "equilibrium", "exaggeration", "examination", "experimentation", "fascination", "formulation", "functionality", "fundamental", "geochemistry",
        "geophysics", "hallucination", "hermeneutics", "hieroglyphic", "hospitality", "illustration", "implementation", "inflammation", "innovation", "infrastructure"

    };
    
    
    private static final String[] MEDIUM_WORDS = {
        "school", "friend", "family", "mother", "father", "sister", "brother", "teacher",
        "student", "pencil", "paper", "window", "garden", "kitchen", "bedroom", "bathroom",
        "library", "hospital", "restaurant", "supermarket", "playground", "swimming",
        "reading", "writing", "drawing", "singing", "dancing", "cooking", "cleaning", "shopping",
        "market", "station", "holiday", "picnic", "journey", "message", "answer", "question", "picture", "birthday",
        "pocket", "bottle", "napkin", "tissue", "remote", "folder", "schoolbag", "homework", "notebook", "textbook",
        "marker", "eraser", "ruler", "scissors", "sharpener", "stapler", "calculator", "blackboard", "whiteboard", "projector",
        "science", "history", "English", "mathematics", "geography", "biology", "chemistry", "physics", "computer", "music",
        "violin", "guitar", "trumpet", "piano", "recorder", "drummer", "singer", "actor", "artist", "dancer",
        "clothes", "sweater", "jacket", "blanket", "curtain", "cushion", "windowpane", "television", "cellphone", "charger",
        "printer", "scanner", "monitor", "keyboard", "battery", "speaker", "antenna", "controller", "internet", "website",
        "chicken", "sandwich", "sausage", "vegetable", "tomato", "potato", "onion", "garlic", "cabbage", "lettuce",
        "carrot", "broccoli", "spinach", "banana", "orange", "grapes", "peach", "plum", "cherry", "strawberry",
        "mountain", "valley", "forest", "desert", "ocean", "river", "stream", "volcano", "island", "peninsula",
        "continent", "country", "capital", "village", "neighbour", "classmate", "roommate", "teammate", "coach", "referee",
        "player", "athlete", "competition", "champion", "medal", "trophy", "scoreboard", "goalkeeper", "swimmer", "runner",
        "scientist", "explorer", "inventor", "doctor", "nurse", "engineer", "pilot", "driver", "chef", "builder",
        "fireman", "policeman", "astronaut", "author", "painter", "poet", "farmer", "carpenter", "plumber", "mechanic",
        "bakery", "balloon", "barber", "basket", "battery", "beach", "beacon", "beauty", "beetle", "blender",
        "blossom", "boiler", "bonnet", "bouncer", "bracket", "breeze", "bubble", "builder", "burrow", "butcher",
        "cabinet", "camel", "camera", "candle", "canopy", "caravan", "cargo", "carpet", "carrot", "castle",
        "celebrate", "chamber", "chapel", "cheetah", "cheese", "cherry", "chicken", "chimney", "chocolate", "circle",
        "clarinet", "closet", "clover", "clown", "coach", "coconut", "compass", "cookie", "cotton", "cousin",
        "cowboy", "cracker", "crayon", "cricket", "cushion", "dagger", "dealer", "dentist", "desert", "detective",
        "diaper", "digger", "donkey", "doodle", "drawer", "drizzle", "duckling", "dugout", "easel", "echo",
        "editor", "elbow", "emerald", "engineer", "eraser", "excuse", "eyebrow", "eyelid", "fabric", "fairy",
        "falcon", "farmer", "feather", "ferry", "fiddle", "fighter", "filter", "finger", "fisher", "flavor",
        "flower", "fluffy", "folder", "forest", "fossil", "fountain", "freezer", "fridge", "frost", "fungus"
    };
    

    /**
     * Called when the activity is first created.
     * Initializes the game components and sets up the UI.
     * 
     * @param savedInstanceState If the activity is being re-initialized after previously
     *                          being shut down, this Bundle contains the data it most
     *                          recently supplied in onSaveInstanceState(Bundle).
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spellings_game);

        // Initialize components
        database = AppDatabase.getInstance(this);
        preferences = getSharedPreferences("RewardsApp", MODE_PRIVATE);
        rewardsEngine = new RewardsEngine(this);
        random = new Random();

        initializeViews();
        setupButtons();
        initializeVoiceRecognition();
        generateNewWord();
        updateDisplay();
    }

    /**
     * Initializes all UI components and sets up their references.
     */
    private void initializeViews() {
        wordTextView = findViewById(R.id.tv_word);
        scoreTextView = findViewById(R.id.tv_score);
        levelTextView = findViewById(R.id.tv_level);
        statsTextView = findViewById(R.id.tv_stats);
        nextRewardTextView = findViewById(R.id.tv_next_reward);
        difficultyButton = findViewById(R.id.btn_difficulty);
        newWordButton = findViewById(R.id.btn_new_word);
        checkButton = findViewById(R.id.btn_check);
        clearButton = findViewById(R.id.btn_clear);
        voiceButton = findViewById(R.id.btn_voice);
        
        letterButtons = new Button[26];
        for (int i = 0; i < 26; i++) {
            int buttonId = getResources().getIdentifier("btn_letter_" + (char)('a' + i), "id", getPackageName());
            letterButtons[i] = findViewById(buttonId);
        }
    }

    /**
     * Sets up click listeners for all interactive buttons.
     */
    private void setupButtons() {
        difficultyButton.setOnClickListener(v -> showDifficultyDialog());
        newWordButton.setOnClickListener(v -> generateNewWord());
        checkButton.setOnClickListener(v -> checkSpelling());
        clearButton.setOnClickListener(v -> clearSpelling());
        voiceButton.setOnClickListener(v -> startVoiceRecognition());
        
        for (int i = 0; i < letterButtons.length; i++) {
            final int letterIndex = i;
            letterButtons[i].setOnClickListener(v -> addLetter((char)('a' + letterIndex)));
        }
    }

    /**
     * Shows a dialog for selecting difficulty level.
     */
    private void showDifficultyDialog() {
        String[] difficulties = {"Easy", "Medium", "Hard", "Random"};
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Difficulty")
                .setItems(difficulties, (dialog, which) -> {
                    currentDifficulty = difficulties[which];
                    difficultyButton.setText(currentDifficulty);
                    generateNewWord();
                    updateDisplay();
                })
                .show();
    }

    /**
     * Adds a letter to the current spelling attempt.
     * 
     * @param letter The letter to add
     */
    private void addLetter(char letter) {
        userSpelling.append(letter);
        updateWordDisplay();
    }

    /**
     * Clears the current spelling attempt.
     */
    private void clearSpelling() {
        userSpelling.setLength(0);
        updateWordDisplay();
    }

    /**
     * Checks if the current spelling attempt is correct.
     */
    private void checkSpelling() {
        questionsAnswered++;
        String attempt = userSpelling.toString().toLowerCase();
        
        if (attempt.equals(currentWord.toLowerCase())) {
            correctAnswers++;
            currentStreak++;
            Toast.makeText(this, "Correct! Great spelling! 🎉", Toast.LENGTH_SHORT).show();
        } else {
            currentStreak = 0;
            // Check if the word exists in the custom dictionary
            checkWordInDictionary(attempt);
        }

        updateDisplay();
        generateNewWord();

        // Award points every 10 correct answers
        if (correctAnswers % 10 == 0 && correctAnswers > 0) {
            awardPoints();
        }
    }
    
    /**
     * Checks if a word exists in the custom dictionary and asks parent for approval.
     * 
     * @param word The word to check
     */
    private void checkWordInDictionary(String word) {
        new Thread(() -> {
            int wordExists = database.dictionaryWordDao().wordExists(word);
            if (wordExists > 0) {
                // Word exists in dictionary, show correct message
                runOnUiThread(() -> {
                    Toast.makeText(this, "Correct! This word is in our dictionary! 🎉", Toast.LENGTH_LONG).show();
                    correctAnswers++;
                    currentStreak++;
                    updateDisplay();
                });
            } else {
                // Word not in dictionary, ask parent for approval
                runOnUiThread(() -> {
                    showDictionaryRequestDialog(word);
                });
            }
        }).start();
    }
    
    /**
     * Shows a dialog asking the child if they want to ask their parent about this word.
     * 
     * @param word The word to ask about
     */
    private void showDictionaryRequestDialog(String word) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Word Not Found")
                .setMessage("The word '" + word + "' is not in our dictionary. Would you like to ask your parent if this spelling is correct?")
                .setPositiveButton("Ask Parent", (dialog, which) -> {
                    requestParentApproval(word);
                })
                .setNegativeButton("Skip", (dialog, which) -> {
                    Toast.makeText(this, "Wrong! The correct spelling was: " + currentWord, Toast.LENGTH_LONG).show();
                })
                .show();
    }
    
    /**
     * Requests parent approval for a word by adding it to the pending dictionary.
     * 
     * @param word The word to request approval for
     */
    private void requestParentApproval(String word) {
        int childId = preferences.getInt(Constants.PREF_CURRENT_USER_ID, -1);
        if (childId != -1) {
            new Thread(() -> {
                DictionaryWord dictionaryWord = new DictionaryWord(word, childId);
                database.dictionaryWordDao().insert(dictionaryWord);
                
                runOnUiThread(() -> {
                    Toast.makeText(this, "Word '" + word + "' sent to parent for approval! 📝", Toast.LENGTH_LONG).show();
                });
            }).start();
        }
    }

    /**
     * Generates a new word based on the current difficulty level.
     */
    private void generateNewWord() {
        // Reset spelling attempt
        userSpelling.setLength(0);
        
        // Select word based on difficulty
        String[] wordList;
        switch (currentDifficulty) {
            case "Easy":
                wordList = EASY_WORDS;
                break;
            case "Medium":
                wordList = MEDIUM_WORDS;
                break;
            case "Hard":
                wordList = HARD_WORDS;
                break;
            case "Random":
                // Randomly select from all difficulties
                String[][] allWords = {EASY_WORDS, MEDIUM_WORDS, HARD_WORDS};
                wordList = allWords[random.nextInt(allWords.length)];
                break;
            default:
                wordList = EASY_WORDS;
                break;
        }
        
        currentWord = wordList[random.nextInt(wordList.length)];
        
        // Reveal one random letter from the word
        revealedPosition = random.nextInt(currentWord.length());
        revealedLetter = String.valueOf(currentWord.charAt(revealedPosition));
        
        // Display the word with one letter revealed
        displayWordWithRevealedLetter();
        updateWordDisplay();
    }

    /**
     * Displays the word with one letter revealed and underscores for the rest.
     */
    private void displayWordWithRevealedLetter() {
        StringBuilder display = new StringBuilder();
        missingLettersCount = 0;
        for (int i = 0; i < currentWord.length(); i++) {
            if (i == revealedPosition) {
                display.append(revealedLetter);
            } else {
                display.append("_");
                missingLettersCount++;
            }
        }
        wordTextView.setText(display.toString());
        
        // Update missing letters count display
        TextView missingLettersTextView = findViewById(R.id.tv_missing_letters);
        if (missingLettersTextView != null) {
            missingLettersTextView.setText("Missing letters: " + missingLettersCount);
        }
    }

    /**
     * Updates the display of the user's spelling attempt.
     */
    private void updateWordDisplay() {
        String display = userSpelling.toString();
        if (display.isEmpty()) {
            display = "_".repeat(currentWord.length());
        } else {
            // Fill remaining spaces with underscores
            int remaining = currentWord.length() - display.length();
            if (remaining > 0) {
                display += "_".repeat(remaining);
            }
        }
        
        // Update the spelling display
        TextView spellingDisplay = findViewById(R.id.tv_spelling);
        if (spellingDisplay != null) {
            spellingDisplay.setText(display);
        }
    }

    /**
     * Awards points to the current user for game performance.
     */
    private void awardPoints() {
        int childId = preferences.getInt(Constants.PREF_CURRENT_USER_ID, -1);
        if (childId != -1) {
            rewardsEngine.awardPoints(childId, Constants.GAME_SPELLINGS, currentDifficulty, 10, 10, 
                "Spellings game - " + currentDifficulty);
            
            // Save game session
            GameSession session = new GameSession(childId, Constants.GAME_SPELLINGS, currentDifficulty, 10, 10);
            new Thread(() -> database.gameSessionDao().insert(session)).start();
            
            Toast.makeText(this, "🎉 +1 point awarded for 10 correct spellings!", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Updates all display elements with current game state.
     */
    private void updateDisplay() {
        scoreTextView.setText("Score: " + currentScore);
        levelTextView.setText(currentDifficulty + " - Spellings");
        statsTextView.setText("Correct: " + correctAnswers + "/" + questionsAnswered + " | Streak: " + currentStreak);
        
        int nextReward = 10 - (correctAnswers % 10);
        if (nextReward == 10) {
            nextRewardTextView.setText("Next reward in: 10 correct spellings");
        } else {
            nextRewardTextView.setText("Next reward in: " + nextReward + " correct spellings");
        }
    }

    /**
     * Called when the activity is being destroyed.
     * Cleans up resources and shuts down the rewards engine.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        rewardsEngine.shutdown();
    }

    // Voice Recognition Components
    private ActivityResultLauncher<Intent> voiceRecognitionLauncher;

    /**
     * Initializes voice recognition functionality.
     */
    private void initializeVoiceRecognition() {
        voiceRecognitionLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    handleVoiceResult(result.getData());
                }
            }
        );
    }

    /**
     * Starts voice recognition for letter input.
     */
    private void startVoiceRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a letter (A-Z)");
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        
        try {
            voiceRecognitionLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Voice recognition not available on this device", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Handles the result from voice recognition.
     * 
     * @param data The intent data containing voice recognition results
     */
    private void handleVoiceResult(Intent data) {
        ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (results != null && !results.isEmpty()) {
            String spokenText = results.get(0).toUpperCase().trim();
            processVoiceInput(spokenText);
        }
    }

    /**
     * Processes voice input and converts it to letter input.
     * 
     * @param spokenText The text recognized from voice input
     */
    private void processVoiceInput(String spokenText) {
        // Handle single letter input
        if (spokenText.length() == 1) {
            char letter = spokenText.charAt(0);
            if (Character.isLetter(letter)) {
                addLetter(Character.toLowerCase(letter));
                Toast.makeText(this, "Added letter: " + letter, Toast.LENGTH_SHORT).show();
                return;
            }
        }
        
        // Handle spelled out letters (e.g., "A", "B", "C")
        String[] letterWords = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M",
                               "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z"};
        
        for (int i = 0; i < letterWords.length; i++) {
            if (spokenText.equals(letterWords[i])) {
                addLetter((char)('a' + i));
                Toast.makeText(this, "Added letter: " + letterWords[i], Toast.LENGTH_SHORT).show();
                return;
            }
        }
        
        // Handle number words for letters (e.g., "one" = A, "two" = B, etc.)
        String[] numberWords = {"ONE", "TWO", "THREE", "FOUR", "FIVE", "SIX", "SEVEN", "EIGHT", "NINE", "TEN",
                               "ELEVEN", "TWELVE", "THIRTEEN", "FOURTEEN", "FIFTEEN", "SIXTEEN", "SEVENTEEN", "EIGHTEEN", "NINETEEN", "TWENTY",
                               "TWENTY ONE", "TWENTY TWO", "TWENTY THREE", "TWENTY FOUR", "TWENTY FIVE", "TWENTY SIX"};
        
        for (int i = 0; i < numberWords.length; i++) {
            if (spokenText.equals(numberWords[i])) {
                addLetter((char)('a' + i));
                Toast.makeText(this, "Added letter: " + (char)('A' + i), Toast.LENGTH_SHORT).show();
                return;
            }
        }
        
        Toast.makeText(this, "Please say a letter (A-Z) or a number (1-26)", Toast.LENGTH_SHORT).show();
    }
} 