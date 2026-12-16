package uk.ac.exeter.QuinCe.data.Dataset.QC.SensorValues;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.Range;

import uk.ac.exeter.QuinCe.data.Dataset.SensorValue;
import uk.ac.exeter.QuinCe.data.Dataset.QC.Flag;
import uk.ac.exeter.QuinCe.data.Dataset.QC.FlagScheme;
import uk.ac.exeter.QuinCe.data.Dataset.QC.RoutineException;
import uk.ac.exeter.QuinCe.data.Dataset.QC.RoutineFlag;
import uk.ac.exeter.QuinCe.data.Instrument.SensorDefinition.SensorType;

/**
 * A recursive version of the {@link AbstractAutoQCRoutine}, which runs
 * repeatedly until until no new {@link Flag}s are set.
 *
 * <p>
 * Some QC routines operate based on certain data thresholds (e.g. standard
 * deviations). Once a set of values have been flagged, they will be removed
 * from the data being analysed and thus the thresholds will change, resulting
 * in new {@link Flag}s being set. This can result in the user getting stuck in
 * a QC loop because every time the complete the QC, new flags appear.
 * </p>
 *
 * <p>
 * This class overrides the various {@code addFlag} methods from
 * {@link AbstractAutoQCRoutine} class, and captures them in a buffer. After
 * each run the buffer is checked to see if new {@link Flag}s have been added;
 * if they have, the flagged values are removed from the input data and the
 * routine is run again. This continues until no more {@link Flag}s have been
 * added, at which point all the {@link Flag}s will be set in bulk.
 * </p>
 */
public abstract class RecursiveAutoQCRoutine extends AutoQCRoutine {

  /**
   * The flags that have been set by the routine.
   */
  private HashMap<SensorValue, RoutineFlag> flags;

  public RecursiveAutoQCRoutine(FlagScheme flagScheme) {
    super(flagScheme);
  }

  public RecursiveAutoQCRoutine(FlagScheme flagScheme, SensorType sensorType,
    Map<Flag, Range<Double>> limits) {

    super(flagScheme, sensorType, limits);
  }

  @Override
  protected final void qcAction(List<SensorValue> values)
    throws RoutineException {

    flags = new HashMap<SensorValue, RoutineFlag>();

    boolean newFlagsSet = true;

    while (newFlagsSet) {
      int previousFlagCount = flags.size();

      List<SensorValue> filteredValues = values.stream()
        .filter(v -> !flags.containsKey(v)).toList();

      recursiveQcAction(filteredValues);

      if (flags.size() == previousFlagCount) {
        newFlagsSet = false;
      }
    }

    // Add all generated flags to the SensorValues
    for (Map.Entry<SensorValue, RoutineFlag> e : flags.entrySet()) {
      addFlag(e.getKey(), e.getValue());
    }
  }

  /**
   * Perform the QC.
   *
   * <p>
   * This is the equivalent of {@link AutoQCRoutine#qcAction(List)}, which is
   * overridden here to provide the recursive functionality.
   * </p>
   *
   * @param values
   *          The values to be QCed.
   * @throws RoutineException
   *           If the Routine is not configured correctly, or fails during
   *           processing.
   */
  protected abstract void recursiveQcAction(List<SensorValue> values)
    throws RoutineException;

  @Override
  protected void addFlag(SensorValue value, Flag flag, String requiredValue,
    String actualValue) throws RoutineException {

    flags.put(value,
      new RoutineFlag(flagScheme, this, flag, requiredValue, actualValue));
  }
}
