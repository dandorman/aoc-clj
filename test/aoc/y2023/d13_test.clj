(ns aoc.y2023.d13-test
  (:require [aoc.util :as u]
            [aoc.y2023.d13 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2023 13 "example"))

(def input (u/input 2023 13))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 405
                      input 30487))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 400
                      input 31954))
