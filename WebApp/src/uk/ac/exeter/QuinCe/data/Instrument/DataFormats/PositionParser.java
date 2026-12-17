package uk.ac.exeter.QuinCe.data.Instrument.DataFormats;

/**
 * Parse a position string.
 *
 * <p>
 * Used by both {@link LongitudeSpecification} and
 * {@link LatitudeSpecification}. Provides various utility methods for
 * converting different position value types, while concrete instances will
 * perform the logic of establishing how to understand different formats.
 * </p>
 */
public abstract class PositionParser {

  /**
   * The position specification for the parser.
   */
  protected final PositionSpecification specification;

  protected PositionParser(PositionSpecification specification) {
    this.specification = specification;
  }

  /**
   * Convert a combination of a String position value and a hemisphere value
   * into a decimal degrees value (-180 to 180 for longitudes, -90 to 90 for
   * latitudes).
   *
   * <p>
   * The hemisphere value will only be populated where the hemisphere is
   * specified in a separate column to the main value. If the hemisphere is
   * included in the value, or it is implicit in the value (e.g. negative
   * numbers), then {@code hemisphere} should be {@code null}. Conflicts in
   * these aspects (e.g. negative value with a non-{@code null} hemisphere will
   * result in a {@link PositionParseException}.
   * </p>
   *
   * @param value
   *          The position value
   * @param hemisphere
   *          The separate hemisphere value, if required.
   * @return The decimal degrees representation of the value.
   * @throws PositionParseException
   *           If the value cannot be parsed.
   */
  public abstract double parsePosition(String value, String hemisphere)
    throws PositionParseException;

  /**
   * Convert a pair of degree and decimal minute values to decimal degrees.
   *
   * @param degrees
   *          The degrees.
   * @param minutes
   *          The decimal minutes.
   * @return The decimal degrees.
   * @throws PositionParseException
   *           If the supplied values are invalid.
   */
  protected double calculateDecimalDegrees(int degrees, double minutes)
    throws PositionParseException {

    if (minutes < 0D || minutes >= 60D) {
      throw new PositionParseException("minutes", minutes);
    }

    double result;

    if (degrees >= 0) {
      result = degrees + (minutes / 60D);
    } else {
      result = degrees - (minutes / 60D);
    }

    return result;
  }
}
