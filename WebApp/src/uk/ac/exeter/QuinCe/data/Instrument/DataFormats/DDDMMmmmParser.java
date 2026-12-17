package uk.ac.exeter.QuinCe.data.Instrument.DataFormats;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * {@link PositionParser} instance for formats that contain the position in the
 * form {@code DDMM.mmm}. The hemisphere can be situated in various locations,
 * specified in the constructor.
 */
public class DDDMMmmmParser extends PositionParser {

  /**
   * Indicates that the hemisphere is in a separate field to the value.
   */
  protected static final int HEMISPHERE_SEPARATE = 0;

  /**
   * Indicates that the hemisphere is at the front of the value, i.e.
   * {@code H DDMM.mmm}.
   */
  protected static final int HEMISPHERE_FRONT = 1;

  /**
   * Indicates that the hemisphere is at the front of the value, i.e.
   * {@code DDMM.mmm H}.
   */
  protected static final int HEMISPHERE_END = 2;

  /**
   * Indicates that the hemisphere is implicit in the numeric value, i.e. the
   * degrees can be negative.
   */
  protected static final int HEMISPHERE_IMPLICIT = 3;

  /**
   * {@code DDMM.mmm} regex for values where the hemisphere is not implicit.
   */
  private static final Pattern HEMISPHERE_EXPLICIT_PATTERN = Pattern
    .compile("([\\d]*)(\\d\\d\\.[\\d]*)");

  /**
   * {@code DDMM.mmm} regex for values where the hemisphere is implicit.
   */
  private static final Pattern HEMISPHERE_IMPLICIT_PATTERN = Pattern
    .compile("([-\\d]*)(\\d\\d\\.[\\d]*)");

  /**
   * Regex group identifier for degrees.
   */
  private static final int DEGREES = 1;

  /**
   * Regex group identifier for minutes.
   */
  private static final int MINUTES = 2;

  /**
   * The hemisphere type for the format being processed.
   */
  private int hemisphereType;

  protected DDDMMmmmParser(PositionSpecification specification,
    int hemisphereType) throws PositionParseException {
    super(specification);

    if (hemisphereType != HEMISPHERE_SEPARATE
      && hemisphereType != HEMISPHERE_FRONT && hemisphereType != HEMISPHERE_END
      && hemisphereType != HEMISPHERE_IMPLICIT) {

      throw new PositionParseException("hemisphereType", hemisphereType);
    }

    this.hemisphereType = hemisphereType;
  }

  @Override
  public double parsePosition(String value, String hemisphere)
    throws PositionParseException {

    double numericValue = 0D;
    String extractedHemisphere = null;

    if (hemisphereType != HEMISPHERE_SEPARATE && null != hemisphere) {
      throw new PositionParseException("hemisphere", "not null");
    }

    switch (hemisphereType) {
    case HEMISPHERE_SEPARATE: {
      extractedHemisphere = hemisphere;
      numericValue = parseDDDMMmmm(value);
      break;
    }
    case HEMISPHERE_FRONT: {
      String[] split = value.split(" ");
      extractedHemisphere = split[0];
      if (!specification.isHemisphereValid(extractedHemisphere)) {
        throw new PositionParseException("hemisphere", extractedHemisphere);
      }
      numericValue = parseDDDMMmmm(split[1]);
      break;
    }
    case HEMISPHERE_END: {
      String[] split = value.split(" ");
      extractedHemisphere = split[1];
      if (!specification.isHemisphereValid(extractedHemisphere)) {
        throw new PositionParseException("hemisphere", extractedHemisphere);
      }
      numericValue = parseDDDMMmmm(split[0]);
      break;
    }
    case HEMISPHERE_IMPLICIT: {
      numericValue = parseDDDMMmmm(value);
      break;
    }
    }

    if (hemisphereType != HEMISPHERE_IMPLICIT) {
      numericValue = HemisphereMultiplier.apply(numericValue,
        extractedHemisphere);
    }

    return numericValue;
  }

  /**
   * Parse a {@code DDMM.mmm} value into decimal degrees.
   *
   * @param value
   *          The value to be parsed.
   * @return The decimal degrees.
   * @throws PositionParseException
   *           If the value cannot be parsed, or the parsed value is invalid.
   */
  private double parseDDDMMmmm(String value) throws PositionParseException {
    Pattern p = hemisphereType == HEMISPHERE_IMPLICIT
      ? HEMISPHERE_IMPLICIT_PATTERN
      : HEMISPHERE_EXPLICIT_PATTERN;

    Matcher matcher = p.matcher(value);

    if (!matcher.matches()) {
      throw new PositionParseException(value);
    }

    int degrees = Integer.parseInt(matcher.group(DEGREES));
    double minutes = Double.parseDouble(matcher.group(MINUTES));

    if (hemisphereType != HEMISPHERE_IMPLICIT && degrees < 0) {
      throw new PositionParseException(value);
    }

    return calculateDecimalDegrees(degrees, minutes);
  }
}
