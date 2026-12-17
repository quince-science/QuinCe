package uk.ac.exeter.QuinCe.data.Instrument.DataFormats;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Specifies the latitude format for a data file
 */
public class LatitudeSpecification extends PositionSpecification {

  private static List<String> HEMISPHERE_VALUES;

  /**
   * Indicates that latitudes are between -90 and 90
   */
  public static final int FORMAT_MINUS90_90 = 0;

  public static final String NAME_MINUS90_90 = "-90° to 90°";

  /**
   * Indicates that longitudes are between 0 and 90, with a separate column
   * specifying the hemisphere
   */
  public static final int FORMAT_0_90 = 1;

  public static final String NAME_0_90 = "0° to 90°; separate hemisphere";

  /**
   * Indicates a format of hemisphere, degrees and decimal minutes
   */
  public static final int FORMAT_H_D_M = 2;

  public static final String NAME_H_D_M = "H DD MM.mmm";

  private static LinkedHashMap<Integer, String> formats = null;

  public static final int FORMAT_H__DDDMMmmm = 3;

  public static final String NAME_H__DDDMMmmm = "H | DDDMM.mmm";

  public static final int FORMAT_DDDMMmmm = 4;

  public static final String NAME_DDDMMmmm = "(-)DDDMM.mmm";

  public static final int FORMAT_H_DDDMMmmm = 5;

  public static final String NAME_H_DDDMMmmm = "H DDDMM.mmm";

  public static final int FORMAT_DDDMMmmm_H = 6;

  public static final String NAME_DDDMMmmm_H = "DDDMM.mmm H";

  static {
    formats = new LinkedHashMap<Integer, String>();

    formats.put(FORMAT_MINUS90_90, NAME_MINUS90_90);
    formats.put(FORMAT_0_90, NAME_0_90);
    formats.put(FORMAT_H_D_M, NAME_H_D_M);
    formats.put(FORMAT_H__DDDMMmmm, NAME_H__DDDMMmmm);
    formats.put(FORMAT_DDDMMmmm, NAME_DDDMMmmm);
    formats.put(FORMAT_H_DDDMMmmm, NAME_H_DDDMMmmm);
    formats.put(FORMAT_DDDMMmmm_H, NAME_DDDMMmmm_H);

    HEMISPHERE_VALUES = Arrays.asList("N", "n", "S", "s");
  }

  /**
   * Basic constructor
   */
  public LatitudeSpecification() {
    super();
  }

  /**
   * Constructor for a complete specification
   *
   * @param format
   *          The format
   * @param valueColumn
   *          The value column
   * @param hemisphereColumn
   *          The hemisphere column
   * @throws PositionException
   *           If the specification is incomplete or invalid
   */
  public LatitudeSpecification(int format, int valueColumn,
    int hemisphereColumn) throws PositionException {
    super(format, valueColumn, hemisphereColumn);
  }

  @Override
  public boolean formatValid(int format) {
    return (format >= 0 && format <= 6);
  }

  @Override
  public boolean hemisphereRequired() {
    return (format == FORMAT_0_90 || format == FORMAT_H__DDDMMmmm);
  }

  @Override
  protected PositionParser getParser() throws PositionException {
    if (null == parser) {
      switch (format) {
      case FORMAT_MINUS90_90: {
        parser = new DecimalDegreesParser(this);
        break;
      }
      case FORMAT_0_90: {
        parser = new DecimalDegreesParser(this);
        break;
      }
      case FORMAT_H_D_M: {
        parser = new H_D_MParser(this);
        break;
      }
      case FORMAT_H__DDDMMmmm: {
        parser = new DDDMMmmmParser(this, DDDMMmmmParser.HEMISPHERE_SEPARATE);
        break;
      }
      case FORMAT_H_DDDMMmmm: {
        parser = new DDDMMmmmParser(this, DDDMMmmmParser.HEMISPHERE_FRONT);
        break;
      }
      case FORMAT_DDDMMmmm_H: {
        parser = new DDDMMmmmParser(this, DDDMMmmmParser.HEMISPHERE_END);
        break;
      }
      case FORMAT_DDDMMmmm: {
        parser = new DDDMMmmmParser(this, DDDMMmmmParser.HEMISPHERE_IMPLICIT);
        break;
      }
      default: {
        throw new PositionException("Unknown format " + format);
      }
      }
    }
    return parser;

  }

  @Override
  protected double getMin() {
    return -90D;
  }

  @Override
  protected double getMax() {
    return 90D;
  }

  public static LinkedHashMap<Integer, String> getFormats() {
    return formats;
  }

  @Override
  protected List<String> getValidHemisphereValues() {
    return HEMISPHERE_VALUES;
  }
}
