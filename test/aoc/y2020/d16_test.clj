(ns aoc.y2020.d16-test
  (:require [aoc.y2020.d16 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [day-resource]]
            [clojure.string :as str]
            [clojure.test :refer :all]))

(deftest part-1-test
  (testing "example input"
    (let [input (str/join \newline ["class: 1-3 or 5-7"
                                    "row: 6-11 or 33-44"
                                    "seat: 13-40 or 45-50"
                                    ""
                                    "your ticket:"
                                    "7,1,14"
                                    ""
                                    "nearby tickets:"
                                    "7,3,47"
                                    "40,4,50"
                                    "55,2,20"
                                    "38,6,12"])]
      (is (= 71 (part-1 input)))))
  (testing "input"
    (is (= 21071 (part-1 (slurp (day-resource 16)))))))

(deftest part-2-test
  ; no example; doesn't have the right fields
  (is (= 3429967441937 (part-2 (slurp (day-resource 16))))))
