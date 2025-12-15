using { sqm.db as db } from '../db/schema';

service SQMService {

  entity Items as projection on db.Items;

  @readonly
  @cds.persistence.skip
  entity SiteValueHelp {
    key Code : String(10);
        Name : String(80);
  }
}
