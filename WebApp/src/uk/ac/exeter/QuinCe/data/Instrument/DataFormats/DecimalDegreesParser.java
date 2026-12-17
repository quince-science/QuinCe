package uk.ac.exeter.QuinCe.data.Instrument.DataFormats;

public class DecimalDegreesParser extends PositionParser {

  public DecimalDegreesParser(PositionSpecification specification) {
    super(specification);
  }

  @Override
  public double parsePosition(String value, String hemisphere)
    throws PositionParseException {

    double result;

    try {
      result = Double.parseDouble(value);
    } catch (NumberFormatException e) {
      throw new PositionParseException(value);
    }

    if (null != hemisphere) {
      if (result < 0) {
        throw new PositionParseException(
          "Negative position with specified hemisphere", result);
      }

      result = HemisphereMultiplier.apply(result, hemisphere);
    }

    return result;
  }
}
