using SQMService from './service';

annotate SQMService.Items with {
  MfgSiteCode @Common.ValueList: {
    $Type: 'Common.ValueListType',
    CollectionPath: 'SiteValueHelp',
    Parameters: [
      { $Type: 'Common.ValueListParameterInOut', LocalDataProperty: MfgSiteCode, ValueListProperty: 'Code' },
      { $Type: 'Common.ValueListParameterDisplayOnly', ValueListProperty: 'Name' }
    ]
  };

  ProtoTypeSiteCode @Common.ValueList: {
    $Type: 'Common.ValueListType',
    CollectionPath: 'SiteValueHelp',
    Parameters: [
      { $Type: 'Common.ValueListParameterInOut', LocalDataProperty: ProtoTypeSiteCode, ValueListProperty: 'Code' },
      { $Type: 'Common.ValueListParameterDisplayOnly', ValueListProperty: 'Name' }
    ]
  };

  ShipFromSiteCode @Common.ValueList: {
    $Type: 'Common.ValueListType',
    CollectionPath: 'SiteValueHelp',
    Parameters: [
      { $Type: 'Common.ValueListParameterInOut', LocalDataProperty: ShipFromSiteCode, ValueListProperty: 'Code' },
      { $Type: 'Common.ValueListParameterDisplayOnly', ValueListProperty: 'Name' }
    ]
  };
};
