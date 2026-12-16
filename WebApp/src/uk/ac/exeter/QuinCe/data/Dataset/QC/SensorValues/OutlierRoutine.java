package uk.ac.exeter.QuinCe.data.Dataset.QC.SensorValues;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.Range;
import org.apache.commons.math3.stat.descriptive.moment.StandardDeviation;
import org.apache.commons.math3.stat.descriptive.rank.Median;

import uk.ac.exeter.QuinCe.data.Dataset.SensorValue;
import uk.ac.exeter.QuinCe.data.Dataset.QC.Flag;
import uk.ac.exeter.QuinCe.data.Dataset.QC.FlagScheme;
import uk.ac.exeter.QuinCe.data.Dataset.QC.RoutineException;
import uk.ac.exeter.QuinCe.data.Dataset.QC.RoutineFlag;
import uk.ac.exeter.QuinCe.data.Instrument.SensorDefinition.SensorType;

public class OutlierRoutine extends RecursiveAutoQCRoutine {

  private static final int WINDOW_SIZE = 1000;

  public OutlierRoutine(FlagScheme flagScheme) {
    super(flagScheme);
  }

  public OutlierRoutine(FlagScheme flagScheme, SensorType sensorType,
    Map<Flag, Range<Double>> limits) {
    super(flagScheme, sensorType, limits);
  }

  @Override
  protected void recursiveQcAction(List<SensorValue> values)
    throws RoutineException {

    double stdevLimit = limits.get(flagScheme.getBadFlag()).getMaximum();
    StandardDeviation stdevCalculator = new StandardDeviation();
    Median medianCalculator = new Median();

    double[] valuesArray = (double[]) values.stream()
      .mapToDouble(v -> v.getDoubleValue().doubleValue()).toArray();

    /*
     * We set all flags to Bad by default. If a value is ever found to be within
     * the stdev limit, we set it Good. Then at the end we flag all the
     * remaining Bad flags because they were never found within any window's
     * limit.
     */
    Flag[] flags = new Flag[valuesArray.length];
    Arrays.fill(flags, flagScheme.getBadFlag());

    int windowStart = 0;
    boolean finished = false;

    while (!finished) {
      int windowLength = WINDOW_SIZE;
      if (windowStart + windowLength >= valuesArray.length) {
        windowLength = valuesArray.length - windowStart;

        // Stop after this loop
        finished = true;
      }

      double stdev = stdevCalculator.evaluate(valuesArray, windowStart,
        windowLength);
      double median = medianCalculator.evaluate(valuesArray, windowStart,
        windowLength);

      for (int i = windowStart; i < windowStart + windowLength; i++) {
        double diffFromMean = Math.abs(valuesArray[i] - median);

        if (diffFromMean <= (stdev * stdevLimit)) {
          flags[i] = flagScheme.getGoodFlag();
        }
      }

      windowStart++;
    }

    for (int i = 0; i < flags.length; i++) {
      if (flags[i].equals(flagScheme.getBadFlag())) {
        addFlag(values.get(i), flagScheme.getBadFlag(), stdevLimit, null);
      }
    }
  }

  /**
   * Get the short form QC message
   *
   * @return The short QC message
   */
  @Override
  public String getShortMessage() {
    return "Standard deviation is too large";
  }

  /**
   * Get the long form QC message
   *
   * @param requiredValue
   *          The value required by the routine
   * @param actualValue
   *          The value received by the routine
   * @return The long form message
   */
  @Override
  public String getLongMessage(RoutineFlag flag) {
    return "Standard deviation is " + flag.getActualValue() + ", should be <= "
      + flag.getRequiredValue();
  }
}
