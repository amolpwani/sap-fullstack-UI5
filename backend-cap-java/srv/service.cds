using { sqm.db as my } from '../db/schema';

@path: 'service/sqm'
service SQMService {
  entity Items as projection on my.Items;

  @readonly
  @cds.persistence.skip
  entity SiteValueHelp {
    key Code : String(10);
        Name : String(80);
  }
}
