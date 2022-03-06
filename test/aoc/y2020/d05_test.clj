(ns aoc.y2020.d05-test
  (:require [aoc.y2020.d05 :as day-05 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [resource-lines]]
            [clojure.test :refer [are deftest is testing]]))

(deftest parse-test
  (are [seat-id input] (= seat-id (day-05/parse input))
                       357 "FBFBBFFRLR"
                       567 "BFFFBBFRRR"
                       119 "FFFBBBFRRR"
                       820 "BBFFBBFRLL"))

(deftest part-1-test
  (is (= 913 (part-1 (resource-lines "day-05.txt")))))

(deftest part-2-test
  (is (= 717 (part-2 (resource-lines "day-05.txt")))))
