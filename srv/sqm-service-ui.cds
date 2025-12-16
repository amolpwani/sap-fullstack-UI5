using SQMService from './sqm-service';

////////////////////////////////////////////////////////////////////////////
//
//	Value Help Annotations
//
annotate SQMService.Items with {
  MfgSiteCode @(
    Common.ValueList: {
      $Type: 'Common.ValueListType',
      CollectionPath: 'SiteValueHelp',
      Parameters: [
        { $Type: 'Common.ValueListParameterInOut', LocalDataProperty: MfgSiteCode, ValueListProperty: 'Code' },
        { $Type: 'Common.ValueListParameterDisplayOnly', ValueListProperty: 'Name' }
      ]
    }
  );

  ProtoTypeSiteCode @(
    Common.ValueList: {
      $Type: 'Common.ValueListType',
      CollectionPath: 'SiteValueHelp',
      Parameters: [
        { $Type: 'Common.ValueListParameterInOut', LocalDataProperty: ProtoTypeSiteCode, ValueListProperty: 'Code' },
        { $Type: 'Common.ValueListParameterDisplayOnly', ValueListProperty: 'Name' }
      ]
    }
  );

  ShipFromSiteCode @(
    Common.ValueList: {
      $Type: 'Common.ValueListType',
      CollectionPath: 'SiteValueHelp',
      Parameters: [
        { $Type: 'Common.ValueListParameterInOut', LocalDataProperty: ShipFromSiteCode, ValueListProperty: 'Code' },
        { $Type: 'Common.ValueListParameterDisplayOnly', ValueListProperty: 'Name' }
      ]
    }
  );
};

////////////////////////////////////////////////////////////////////////////
//
//	Items List Page
//
annotate SQMService.Items with @(
	UI.SelectionFields: [ MfgSiteCode, ProtoTypeSiteCode, ShipFromSiteCode ],
	UI.LineItem: [
		{Value: MfgSiteCode},
		{Value: ProtoTypeSiteCode},
		{Value: ShipFromSiteCode}
	],
	UI.HeaderInfo: {
		TypeName: 'Item',
		TypeNamePlural: 'Items',
		Title: {Value: MfgSiteCode}
	}
);

////////////////////////////////////////////////////////////////////////////
//
//	Items Object Page
//
annotate SQMService.Items with @(
	UI.Facets: [
		{$Type: 'UI.ReferenceFacet', Label: 'General Information', Target: '@UI.FieldGroup#GeneralInformation'},
	],
	UI.FieldGroup#GeneralInformation: {
		Data: [
			{Value: MfgSiteCode},
			{Value: ProtoTypeSiteCode},
			{Value: ShipFromSiteCode}
		]
	}
);

