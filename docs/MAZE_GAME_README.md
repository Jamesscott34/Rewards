# Maze Game - Children's Rewards App

## Overview
The Maze Game is an engaging component of the Children's Rewards App that helps children develop spatial reasoning, problem-solving skills, and strategic thinking while earning points. The game features procedurally generated mazes, multiple objectives, fog of war mechanics, and progressive difficulty scaling.

## 🎯 Features

### Core Gameplay:
- **Procedural Maze Generation**: Unique mazes created using depth-first search algorithm
- **Multiple Objectives**: 2+ objectives to collect before completing levels
- **Fog of War**: Dynamic visibility that increases difficulty with level progression
- **Dual Controls**: Touch-based movement and directional button controls
- **Continuous Movement**: Long-press for continuous movement until wall collision
- **Progressive Difficulty**: More objectives and reduced visibility at higher levels

### Educational Benefits:
- **Spatial Reasoning**: Improves understanding of space and navigation
- **Problem-Solving**: Develops strategic thinking and planning skills
- **Hand-Eye Coordination**: Enhances motor skills and coordination
- **Persistence**: Builds determination to complete challenging tasks

## 📁 Files Structure

### Core Game Files:
```
app/src/main/java/com/jdscott/rewards/games/maze/
├── MazeGameActivity.java           # Main game activity
├── MazeView.java                   # Custom view for maze rendering
└── activity_maze_game.xml          # Game UI layout
```

### Key Components:
- **MazeGameActivity**: Main game logic and state management
- **MazeView**: Custom view for drawing maze elements
- **Objective System**: Multiple collectible objectives per level
- **Fog of War**: Dynamic visibility mechanics
- **Collision Detection**: Wall and boundary checking

## 🎮 Game Mechanics

### Maze Generation:
- **Algorithm**: Recursive depth-first search
- **Size**: Configurable maze dimensions
- **Complexity**: Increases with level progression
- **Uniqueness**: Each maze is procedurally generated

### Objective System:
- **Level 1-19**: 2 objectives to collect
- **Level 20+**: 3 objectives to collect
- **Progressive Scaling**: More objectives at higher levels
- **Collection Tracking**: Visual feedback for collected objectives

### Fog of War Mechanics:
- **Level 1-4**: Full maze visibility
- **Level 5-9**: Partial visibility (sections covered)
- **Level 10+**: Limited visibility (behind player position)
- **Difficulty Scaling**: Reduced visibility increases challenge

### Scoring System:
- **Level Completion**: 1 point per completed level
- **Objective Collection**: All objectives must be collected
- **Session Tracking**: Total attempts and success rate
- **Progress Persistence**: Level advancement tracking

## 🔧 Technical Implementation

### Maze Generation Algorithm:
```java
// Recursive depth-first search maze generation
private void generateMazeRecursive(int x, int z) {
    mazeGrid[x][z] = false; // Path
    
    // Define directions: up, right, down, left
    int[][] directions = {{-2, 0}, {0, 2}, {2, 0}, {0, -2}};
    
    // Shuffle directions for randomness
    for (int i = directions.length - 1; i > 0; i--) {
        int j = random.nextInt(i + 1);
        int[] temp = directions[i];
        directions[i] = directions[j];
        directions[j] = temp;
    }
    
    // Try each direction
    for (int[] dir : directions) {
        int nx = x + dir[0];
        int nz = z + dir[1];
        
        if (nx > 0 && nx < mazeSize - 1 && nz > 0 && nz < mazeSize - 1 && mazeGrid[nx][nz]) {
            // Carve path
            mazeGrid[x + dir[0]/2][z + dir[1]/2] = false;
            generateMazeRecursive(nx, nz);
        }
    }
}
```

### Objective Placement:
```java
// Place objectives in valid maze positions
private void generateObjectives() {
    objectives.clear();
    int objectiveCount = currentLevel >= 20 ? 3 : 2;
    
    for (int i = 0; i < objectiveCount; i++) {
        boolean validPosition = false;
        int attempts = 0;
        
        while (!validPosition && attempts < 100) {
            int x = random.nextInt(mazeSize - 2) + 1;
            int z = random.nextInt(mazeSize - 2) + 1;
            
            if (!mazeGrid[x][z] && !isPositionOccupied(x, z)) {
                objectives.add(new Objective(x, z, i));
                validPosition = true;
            }
            attempts++;
        }
    }
}
```

### Fog of War Implementation:
```java
// Dynamic visibility based on level
private void updateMapVisibility() {
    if (currentLevel >= 10) {
        // Limited visibility - only show behind player
        fogOfWarEnabled = true;
        visibilityRadius = 3;
    } else if (currentLevel >= 5) {
        // Partial visibility - sections covered
        fogOfWarEnabled = true;
        visibilityRadius = 5;
    } else {
        // Full visibility
        fogOfWarEnabled = false;
    }
}
```

## 🎨 User Interface

### Game Screen Layout:
1. **Header Section**: Level, score, and objectives count
2. **Maze View**: Custom view for maze rendering
3. **Directional Controls**: Arrow buttons for movement
4. **Progress Indicators**: Objectives collected counter
5. **Status Messages**: Game state and feedback

### Visual Design:
- **Clean Maze Display**: Clear wall and path visualization
- **Objective Markers**: Distinctive gold-colored objectives
- **Player Indicator**: Blue square representing the player
- **Exit Marker**: Green square for level completion
- **Fog of War**: Gray overlay for limited visibility

## 📊 Statistics and Analytics

### Session Metrics:
- **Total Attempts**: Number of level attempts
- **Completed Levels**: Number of successful completions
- **Success Rate**: Percentage of completed levels
- **Session Duration**: Time spent playing
- **Objectives Collected**: Total objectives gathered

### Performance Tracking:
- **Historical Data**: Long-term progress monitoring
- **Level Progression**: Advancement through difficulty levels
- **Completion Times**: Speed of level completion
- **Retry Patterns**: Analysis of failed attempts

## 🎯 Educational Benefits

### Cognitive Development:
- **Spatial Awareness**: Understanding of 2D space and navigation
- **Problem-Solving**: Strategic planning and decision-making
- **Memory Enhancement**: Remembering maze layouts and paths
- **Logical Thinking**: Systematic approach to navigation

### Learning Outcomes:
- **Navigation Skills**: Ability to find optimal paths
- **Strategic Planning**: Forward-thinking and route planning
- **Persistence**: Determination to complete challenging tasks
- **Spatial Reasoning**: Understanding of spatial relationships

## 🔧 Customization Options

### Maze Configuration:
```java
// Adjust maze size and complexity
private void configureMazeForLevel() {
    mazeSize = 10 + (currentLevel / 5); // Larger mazes at higher levels
    wallThickness = 1;
    pathWidth = 1;
}
```

### Difficulty Adjustment:
```java
// Modify objective count and visibility
private void updateDifficultySettings() {
    objectiveCount = currentLevel >= 20 ? 3 : 2;
    fogOfWarLevel = currentLevel >= 5 ? true : false;
    visibilityRadius = currentLevel >= 10 ? 3 : 5;
}
```

### Scoring Modification:
```java
// Adjust points per completed level
private static final int POINTS_PER_LEVEL = 1;
// Change to 2 for double points, etc.
```

## 🚀 Integration with Rewards System

### Point System:
- **Earning Mechanism**: 1 point per completed level
- **Database Storage**: Points saved to child's account
- **Progress Tracking**: Session data linked to user profile
- **Parent Monitoring**: Real-time progress visibility

### Achievement Features:
- **Level Milestones**: Celebrations for level completions
- **Objective Collection**: Feedback for gathering objectives
- **Progress Visualization**: Clear advancement indicators
- **Motivation Elements**: Encouraging messages and rewards

## 📱 Mobile Optimization

### Performance Features:
- **Smooth Rendering**: Optimized maze drawing
- **Responsive Controls**: Touch and button input handling
- **Battery Efficient**: Minimal resource usage
- **Offline Capable**: Works without internet connection

### Accessibility Features:
- **Large Controls**: Easy-to-tap directional buttons
- **High Contrast**: Clear visual distinction between elements
- **Touch Friendly**: Responsive touch-based movement
- **Visual Feedback**: Clear indication of player position

## 🎮 Usage Instructions

### For Children:
1. **Start Level**: Begin a new maze level
2. **Explore Maze**: Navigate through the maze using controls
3. **Collect Objectives**: Find and touch all gold objectives
4. **Find Exit**: Locate the green exit square
5. **Complete Level**: Reach exit after collecting all objectives
6. **Continue Playing**: Progress to next level for more points

### For Parents:
1. **Monitor Progress**: Check level completion and success rates
2. **Review Performance**: Analyze completion times and patterns
3. **Encourage Practice**: Motivate regular maze-solving practice
4. **Track Development**: Monitor spatial reasoning improvement

## 🔧 Control Systems

### Dual Control Support:
- **Touch Movement**: Tap and drag for player movement
- **Button Controls**: Arrow buttons for directional movement
- **Continuous Movement**: Long-press for automatic movement
- **Seamless Switching**: Can use both control methods interchangeably

### Input Handling:
```java
// Touch-based movement
public void handlePlayerMove(float x, float y) {
    if (gameCompleted || gameFailed) return;
    
    float dx = x - playerX;
    float dy = y - playerY;
    float distance = (float) Math.sqrt(dx * dx + dy * dy);
    
    if (distance > 0) {
        float moveSpeed = 20;
        float moveX = (dx / distance) * moveSpeed;
        float moveY = (dy / distance) * moveSpeed;
        
        if (!checkWallCollision(playerX + moveX, playerY + moveY)) {
            playerX += moveX;
            playerY += moveY;
            updateDisplay();
        }
    }
}
```

## 🔮 Future Enhancements

### Planned Features:
1. **Power-ups**: Speed boosts, teleportation, wall-passing
2. **Enemy Obstacles**: Moving obstacles to avoid
3. **Time Challenges**: Speed-based level completion
4. **Multiplayer Mode**: Competitive maze racing
5. **Custom Mazes**: Parent-created maze designs
6. **Achievement System**: Special rewards for milestones

### Technical Improvements:
1. **AI Pathfinding**: Intelligent enemy movement
2. **Advanced Graphics**: Enhanced visual effects
3. **Sound Effects**: Audio feedback for actions
4. **Analytics Dashboard**: Detailed performance tracking

## 🎯 Success Metrics

### Learning Outcomes:
- **Spatial Reasoning**: Improved navigation abilities
- **Problem-Solving**: Faster maze completion times
- **Strategic Thinking**: Better route planning skills
- **Persistence**: Increased completion rates

### Engagement Metrics:
- **Session Duration**: Time spent playing per session
- **Return Rate**: Frequency of game usage
- **Level Progression**: Advancement through difficulty
- **Point Accumulation**: Consistent point earning patterns

## 📚 Educational Standards

### Curriculum Alignment:
- **Spatial Reasoning**: Aligns with geometry and spatial awareness standards
- **Problem-Solving**: Supports logical thinking development
- **Grade Level**: Appropriate for elementary school students
- **Skill Progression**: Logical difficulty advancement

### Learning Objectives:
- **Navigation Skills**: Ability to find optimal paths
- **Spatial Awareness**: Understanding of 2D space
- **Strategic Planning**: Forward-thinking and route planning
- **Persistence**: Determination to complete challenging tasks

## 🔧 Performance Optimization

### Rendering Optimizations:
- **Efficient Drawing**: Optimized canvas rendering
- **Collision Detection**: Grid-based collision checking
- **Memory Management**: Proper resource disposal
- **Frame Rate**: Target 60 FPS for smooth gameplay

### Mobile Considerations:
- **Battery Life**: Efficient update loops
- **Touch Responsiveness**: Quick input processing
- **Screen Adaptation**: Responsive to different screen sizes
- **Performance Monitoring**: Frame rate and memory tracking

The Maze Game provides engaging spatial reasoning challenges while integrating seamlessly with the rewards system, making problem-solving both educational and entertaining for children. 