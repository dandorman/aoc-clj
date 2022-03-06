(ns aoc.y2020.d15-test
  (:require [aoc.y2020.d15 :refer [nth-spoken]]
            [clojure.test :refer :all]))

(deftest nth-spoken-test
  (are [numbers n spoken] (= spoken (nth-spoken numbers n))
       [0 3 6] 2020 436
       [1 3 2] 2020 1
       [2 1 3] 2020 10
       [1 2 3] 2020 27
       [2 3 1] 2020 78
       [3 2 1] 2020 438
       [3 1 2] 2020 1836
       [19 0 5 1 10 13] 2020 1015
       ; slow, but correct
       #_#_#_[19 0 5 1 10 13] 30000000 201))
