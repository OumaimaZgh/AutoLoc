**impact faible**
* Remove this redundant container annotation. [java:S1710]

* Remove this unused import. [java:S1128]

* Rename this type parameter to match the regular expression '^[A-Z]$'. [java:S119]

* Specify a time zone when using LocalDateTime.now(). [java:S868x]


**impact moyen**


* Define and throw a dedicated exception instead of using a generic one. [java:S112]

* Remove this unused type parameter. [java:S2326]

* Rename this bean to comply with the naming convention. [java:S6830]

* Add a private constructor to hide the implicit public one. [java:S1118]



**impact important** 
* Replace this use of System.out with a logger. [java:S106]

* Replace this persistent entity with a simple POJO or DTO object. [java:S4684]

* Define a constant instead of duplicating this literal "Agence". [java:S1192]

* Add at least one assertion to this test case. [java:S2699]