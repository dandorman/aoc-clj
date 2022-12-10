(ns aoc.y2022.d07-test
  (:require [aoc.util :as u]
            [aoc.y2022.d07 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 7 "example"))

(def input (u/input 2022 7))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 95437
                      input 1243729))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 24933642
                      input 4443914))
