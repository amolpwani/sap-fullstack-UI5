sap.ui.define([
  "sap/ui/core/mvc/Controller",
  "sap/m/MessageToast",
  "sap/m/MessageBox"
], function (Controller, MessageToast, MessageBox) {
  "use strict";

  return Controller.extend("sqm.dropdown.ui.controller.Main", {

    onInit: function () {
      console.log("Main controller initialized");
      var oView = this.getView();
      var oModel = oView.getModel();
      
      if (!oModel) {
        console.error("OData model not available!");
        MessageBox.error("Failed to initialize data model. Please check backend connection.");
        return;
      }
      
      console.log("OData model available:", oModel.getServiceUrl());
      
      // Load data ONCE into native HTML selects - ZERO UI5 UPDATES
      var oBinding = oModel.bindList("/SiteValueHelp", undefined, undefined, undefined, {
        $select: "Code,Name"
      });
      
      oBinding.requestContexts(0, 100).then(function(aContexts) {
        var aSites = aContexts.map(function(oContext) {
          return oContext.getObject();
        });
        
        console.log("✓ Loaded " + aSites.length + " sites:", aSites);
        
        // Populate native HTML selects - NO UI5 RENDERING
        // Use longer timeout and check if elements exist
        var attempts = 0;
        var maxAttempts = 10;
        
        var populateSelects = function() {
          attempts++;
          console.log("Attempt " + attempts + " to populate selects");
          
          var allFound = true;
          ["mfgSelect", "protoSelect", "shipSelect"].forEach(function(id) {
            var select = document.getElementById(id);
            if (!select) {
              console.warn("Element " + id + " not found yet");
              allFound = false;
            }
          });
          
          if (allFound) {
            ["mfgSelect", "protoSelect", "shipSelect"].forEach(function(id) {
              var select = document.getElementById(id);
              // Clear existing options except first
              while (select.options.length > 1) {
                select.remove(1);
              }
              // Add new options
              aSites.forEach(function(site) {
                var option = document.createElement("option");
                option.value = site.Code;
                option.text = site.Code + " - " + site.Name;
                select.add(option);
              });
              console.log("✓ Populated " + id + " with " + aSites.length + " options");
            });
            console.log("✓ All HTML selects populated successfully");
          } else if (attempts < maxAttempts) {
            setTimeout(populateSelects, 200);
          } else {
            console.error("✗ Failed to find HTML select elements after " + maxAttempts + " attempts");
            MessageBox.error("Failed to initialize form controls. Please refresh the page.");
          }
        };
        
        setTimeout(populateSelects, 100);
      }).catch(function(oError) {
        console.error("✗ Failed to load SiteValueHelp:", oError);
        MessageBox.error("Failed to load site data: " + (oError.message || "Unknown error"));
      });
    },

    onClear: function () {
      document.getElementById("mfgSelect").value = "";
      document.getElementById("protoSelect").value = "";
      document.getElementById("shipSelect").value = "";
      MessageToast.show("Form cleared");
    },

    onSave: async function () {
      var oModel = this.getView().getModel();

      var mfg = document.getElementById("mfgSelect").value;
      var proto = document.getElementById("protoSelect").value;
      var ship = document.getElementById("shipSelect").value;

      if (!mfg || !proto || !ship) {
        MessageBox.warning("Please fill all required fields before saving.", {
          title: "Validation Error"
        });
        return;
      }

      try {
        var oListBinding = oModel.bindList("/Items");
        oListBinding.create({
          MfgSiteCode: mfg,
          ProtoTypeSiteCode: proto,
          ShipFromSiteCode: ship
        });

        await oModel.submitBatch("auto");
        MessageToast.show("Site codes saved successfully");
        
        // Clear form after successful save
        this.onClear();
      } catch (e) {
        MessageBox.error((e && e.message) ? e.message : "Failed to save site codes. Please try again.");
      }
    }

  });
});
