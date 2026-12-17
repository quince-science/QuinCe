package uk.ac.exeter.QuinCe.data.Instrument.DataFormats;

/**
 * Parser for {@code H DD MM.mmm} position format.
 */
public class H_D_MParser extends PositionParser {

  public H_D_MParser(PositionSpecification specification) {
    super(specification);
  }

  // For this parser, we ignore the passed in hemisphere value (which will be
  // null because there's no separate column) and use our own extracted
  // hemisphere value.
  @Override
  public double parsePosition(String value, String hemisphereIgnored)
    throws PositionParseException {

    // Split on whitespace
    String[] split = value.split("\\s+");

    if (split.length != 3) {
      throw new PositionParseException(value);
    }

    String hemisphere = split[0];
    if (!specification.isHemisphereValid(hemisphere)) {
      throw new PositionParseException("hemisphere", hemisphere);
    }

    int degrees = Integer.parseInt(split[1]);
    double minutes = Double.parseDouble(split[2]);

    double numericValue = calculateDecimalDegrees(degrees, minutes);

    numericValue = HemisphereMultiplier.apply(numericValue, hemisphere);

    return numericValue;
  }
}
