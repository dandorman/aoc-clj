(ns aoc.y2019.d02-test
  (:require [aoc.util :as u]
            [aoc.y2019.d02 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def input (u/input 2019 2))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      input 5534943))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      input 7603))
