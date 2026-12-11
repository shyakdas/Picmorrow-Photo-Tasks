# A/B testing

Experiments run with **Firebase A/B Testing on Remote Config**. The app side is ready but holds no
experiment yet: `Experiments.all` is empty, so nothing changes for anyone until you add one. Start
only once there is enough traffic for a result (a few thousand weekly users per variant as a rough
guide).

## Adding an experiment

1. Define it in `shared/.../core/experiments/Experiments.kt`:

   ```kotlin
   val HomeEmptyState = Experiment(key = "home_empty_state", variants = listOf("control", "tips"))
   val all: List<Experiment> = listOf(HomeEmptyState)
   ```

   The first variant is the control: everyone gets it offline, on first launch, outside the test, and
   when Remote Config holds a value the app doesn't know. Android registers it as the Remote Config
   default automatically.
2. Branch where the UI differs, by injecting `ExperimentAssignments` (Koin `single`) into the
   ViewModel and calling `variant(Experiments.HomeEmptyState)` at the moment the screen shows. That
   call logs `experiment_exposure` once per launch, so read it there and not at app start.
3. Ship the release with both variants built in.

## Running it in Firebase

1. Firebase console > **A/B Testing** > **Create experiment** > **Remote Config**.
2. Target the app (Android and iOS are separate apps; run one experiment per platform, or two).
3. Variants: set the parameter (`home_empty_state`) to each value from the code (`control`, `tips`).
4. Goal: pick the metric that decides it, for example `task_created` or retention. Add
   `experiment_exposure` as an activation event if you want only exposed users counted.
5. Start it, wait for Firebase to call a leader, then roll out the winner.

## Cleaning up

Once a variant wins, make it the plain code path, delete the `Experiment` and its branch, and stop the
experiment in the console. Leaving old experiments in place only adds dead branches.
