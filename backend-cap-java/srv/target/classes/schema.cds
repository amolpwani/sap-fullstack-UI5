namespace sqm.db;

entity Items {
  key ID : UUID;
  MfgSiteCode        : String(10) not null;
  ProtoTypeSiteCode  : String(10) not null;
  ShipFromSiteCode   : String(10) not null;

  MfgSiteName        : String(80);
  ProtoTypeSiteName  : String(80);
  ShipFromSiteName   : String(80);
}
