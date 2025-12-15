using { sqm.db as db } from './schema';

service SQMService {

  entity Items as projection on db.Items;

  @readonly
  entity SiteValueHelp {
    key Code : String(10);
        Name : String(80);
  }
}
