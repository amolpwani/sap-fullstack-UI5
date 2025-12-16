using { sqm.db as my } from '../db/schema';

service SQMService {
  entity Items as projection on my.Items;

  @readonly
  entity SiteValueHelp {
    key Code : String(10);
        Name : String(80);
  }
}

